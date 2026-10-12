package com.pdk.data.multiController;

import com.pdk.data.Base.MultiConnectionDto;
import com.pdk.data.Base.SegmentDto;
import com.pdk.data.Base.Stop;
import com.pdk.data.Base.ConnectionStopDto;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import com.pdk.data.Base.SegmentDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
public class ConnectionEngine {
    private final StopDAO stopDAO;

    public ConnectionEngine(StopDAO stopDAO) {
        this.stopDAO = stopDAO;
    }

    @Transactional
    public MultiConnectionDto findEalriestConnection(Long fromStationId, Long toStationId, LocalTime time, LocalDate date) {
        return findEalriestConnection(fromStationId, toStationId, time, date, 2);
    }

    @Transactional
    public MultiConnectionDto findEalriestConnection(Long fromStationId, Long toStationId, LocalTime time, LocalDate date, int maxTrains) {

        if (fromStationId == null || toStationId == null || time == null || date == null) {
            throw new IllegalArgumentException("Search parameters cannot be null");
        }
        if (maxTrains < 1) {
            throw new IllegalArgumentException("maxTrains must be at least 1");
        }
        if(maxTrains == 2){
            return findEalriestTwoTrainConnection(fromStationId, toStationId, time, date);
        }

        LocalDateTime searchStart = LocalDateTime.of(date, time);
        Map<Long, LocalDateTime> earliestArrival = new HashMap<>();
        Map<Long, ConnectionPath> bestPath = new HashMap<>();
        Queue<SearchNode> queue = new PriorityQueue<>((a, b) -> a.arrival.compareTo(b.arrival));

        earliestArrival.put(fromStationId, searchStart);
        bestPath.put(fromStationId, new ConnectionPath(fromStationId));
        // start with page 0
        queue.add(new SearchNode(fromStationId, searchStart, bestPath.get(fromStationId), 0));

        while (!queue.isEmpty()) {
            SearchNode current = queue.poll();
            // allow pagination nodes (page>0) to be processed even if arrival isn't the earliest seen
            if (current.page == 0 && !current.arrival.equals(earliestArrival.get(current.stationId))) {
                continue;
            }

            if (current.stationId == toStationId) {
                MultiConnectionDto dto = current.path.toDto();
                if (dto != null) {
                    return dto;
                }
            }

            List<Stop> departures = findBoardableStops(current.stationId, current.arrival.toLocalTime(), date, current.page);
            for (Stop departure : departures) {
                List<Stop> route = departure.getTrain().getRoute();
                int boardingIndex = findStopIndex(route, departure);
                if (boardingIndex < 0) {
                    continue;
                }

                ConnectionPath pathAtDeparture = current.path.copy();
                if (!pathAtDeparture.canBoard(departure, maxTrains)) {
                    continue;
                }

                pathAtDeparture.boardTrain(departure);

                LocalDateTime departureTime = LocalDateTime.of(date, departure.getDepartureTime());
                for (int nextIndex = boardingIndex + 1; nextIndex < route.size(); nextIndex++) {
                    Stop destinationStop = route.get(nextIndex);
                    LocalTime arrivalTime = destinationStop.getArrivalTime() != null
                            ? destinationStop.getArrivalTime()
                            : destinationStop.getDepartureTime();
                    if (arrivalTime == null) {
                        continue;
                    }

                    LocalDateTime arrivalDateTime = LocalDateTime.of(date, arrivalTime);
                    if (arrivalDateTime.isBefore(departureTime) || arrivalDateTime.isBefore(current.arrival)) {
                        continue;
                    }

                    ConnectionPath updatedPath = pathAtDeparture.copy();
                    updatedPath.arriveAt(destinationStop);
                    long destinationStationId = destinationStop.getLocalStationId();

                    LocalDateTime knownArrival = earliestArrival.get(destinationStationId);
                    if (knownArrival == null || arrivalDateTime.isBefore(knownArrival)) {
                        earliestArrival.put(destinationStationId, arrivalDateTime);
                        bestPath.put(destinationStationId, updatedPath);
                        queue.add(new SearchNode(destinationStationId, arrivalDateTime, updatedPath, 0));
                    }
                }
            }

            // After processing this page of departures, if we loaded a full page, schedule loading the next page
            int pageSize = 20; // matches StopDAO default
            if (departures.size() == pageSize) {
                LocalTime lastDeparture = null;
                for (Stop s : departures) {
                    LocalTime d = s.getDepartureTime();
                    if (d != null && (lastDeparture == null || d.isAfter(lastDeparture))) {
                        lastDeparture = d;
                    }
                }
                if (lastDeparture != null) {
                    LocalDateTime nextPageTime = LocalDateTime.of(date, lastDeparture).plusMinutes(1);
                    // enqueue pagination node; it should not affect maxTrains (path unchanged)
                    queue.add(new SearchNode(current.stationId, nextPageTime, current.path.copy(), current.page + 1));
                }
            }
        }

        return null;
    }
    
    @Transactional
    public MultiConnectionDto findEalriestConnection(Long fromStationId, Long toStationId, LocalTime time) {
        return findEalriestConnection(fromStationId, toStationId, time, LocalDate.now(), 2);
    }
    
    /**
     * New two-train-only search engine.
     * It builds a map of stations that have a direct connection to the destination
     * by looking at the next 50 arriving trains at the destination. Then it scans
     * departures from the origin and for each candidate midpoint station finds the
     * next direct train to the destination. Up to 25 candidates are generated and
     * the earliest-arriving one is returned.
     */
    @Transactional
    public MultiConnectionDto findEalriestTwoTrainConnection(Long fromStationId, Long toStationId, LocalTime time, LocalDate date) {
        if (fromStationId == null || toStationId == null || time == null || date == null) {
            throw new IllegalArgumentException("Search parameters cannot be null");
        }

        LocalDateTime searchStart = LocalDateTime.of(date, time);

        // 1) find reachable stations from origin and record earliest arrival and the corresponding Stop objects
        Pageable originPage = PageRequest.of(0, 50, Sort.by(Sort.Direction.ASC, "departureTime"));
        List<Stop> originDepartures = stopDAO.findByStationAndDateTime(fromStationId, date, time, originPage);

        Map<Long, MidpointInfo> earliestMidpoint = new HashMap<>();

        for (Stop departStop : originDepartures) {
            List<Stop> route = departStop.getTrain().getRoute();
            int departIndex = findStopIndex(route, departStop);
            if (departIndex < 0) continue;

            LocalDateTime departureDateTime = LocalDateTime.of(date, departStop.getDepartureTime());
            for (int j = departIndex + 1; j < route.size(); j++) {
                Stop midStop = route.get(j);
                if (!midStop.isStopOnDate(date)) continue;
                LocalTime midTime = midStop.getArrivalTime() != null ? midStop.getArrivalTime() : midStop.getDepartureTime();
                if (midTime == null) continue;
                LocalDateTime arrivalAtMid = LocalDateTime.of(date, midTime);
                if (arrivalAtMid.isBefore(departureDateTime) || arrivalAtMid.isBefore(searchStart)) continue;

                long midStationId = midStop.getLocalStationId();
                MidpointInfo existing = earliestMidpoint.get(midStationId);
                if (existing == null || arrivalAtMid.isBefore(existing.arrivalAtMid)) {
                    earliestMidpoint.put(midStationId, new MidpointInfo(departStop, midStop, arrivalAtMid));
                }
            }
        }

        if (earliestMidpoint.isEmpty()) return null;

        // 2) scan arrivals at destination in ascending arrival time using moving window until up to 25 candidates found
        List<MultiConnectionDto> candidates = new ArrayList<>();
        int pageSize = 20;
        LocalTime destNotBefore = time;
        int maxPages = 50; // safety limit to avoid infinite scanning
        int pagesSearched = 0;

        while (candidates.size() < 25 && pagesSearched < maxPages) {
            Pageable destPage = PageRequest.of(0, pageSize, Sort.by(Sort.Direction.ASC, "arrivalTime"));
            List<Stop> destArrivals = stopDAO.findArrivalsByStationAndDateTime(toStationId, date, destNotBefore, destPage);
            if (destArrivals == null || destArrivals.isEmpty()) break;

            LocalTime lastArrivalTime = null;

            for (Stop destStop : destArrivals) {
                List<Stop> route = destStop.getTrain().getRoute();
                int destIndex = findStopIndex(route, destStop);
                if (destIndex <= 0) continue;

                LocalTime destArrivalTimeLT = destStop.getArrivalTime() != null ? destStop.getArrivalTime() : destStop.getDepartureTime();
                if (destArrivalTimeLT == null) continue;
                LocalDateTime destArrivalDateTime = LocalDateTime.of(date, destArrivalTimeLT);

                if (lastArrivalTime == null || destArrivalTimeLT.isAfter(lastArrivalTime)) {
                    lastArrivalTime = destArrivalTimeLT;
                }

                // scan earlier stops on this dest-bound train to find a midpoint we can reach
                for (int i = 0; i < destIndex && candidates.size() < 25; i++) {
                    Stop midOnSecond = route.get(i);
                    long midStationId = midOnSecond.getLocalStationId();
                    MidpointInfo info = earliestMidpoint.get(midStationId);
                    if (info == null) continue;

                    LocalTime midDepartTimeOnSecond = midOnSecond.getDepartureTime() != null ? midOnSecond.getDepartureTime() : midOnSecond.getArrivalTime();
                    if (midDepartTimeOnSecond == null) continue;
                    LocalDateTime midDepartDateTimeOnSecond = LocalDateTime.of(date, midDepartTimeOnSecond);

                    // we can catch the second train if our arrivalAtMid <= midDepartDateTimeOnSecond
                    if (info.arrivalAtMid.isAfter(midDepartDateTimeOnSecond)) continue;

                    // build path using info.firstDepartureStop -> info.midStopOnFirst, then midOnSecond -> destStop
                    ConnectionPath path = new ConnectionPath(fromStationId);
                    path.boardTrain(info.firstDepartureStop);
                    path.arriveAt(info.midStopOnFirst);
                    path.boardTrain(midOnSecond);
                    path.arriveAt(destStop);

                    MultiConnectionDto dto = path.toDto();
                    if (dto != null) {
                        candidates.add(dto);
                    }
                }
            }

            if (lastArrivalTime == null) break;
            // move window forward to just after last arrival seen
            destNotBefore = lastArrivalTime.plusMinutes(1);
            pagesSearched++;
        }

        if (candidates.isEmpty()) return null;

        MultiConnectionDto best = null;
        for (MultiConnectionDto c : candidates) {
            if (best == null || (c.getArrivalTime() != null && best.getArrivalTime() != null && c.getArrivalTime().isBefore(best.getArrivalTime()))) {
                best = c;
            }
        }

        return best;
    }

    @Transactional
    public List<MultiConnectionDto> findMultipleEalriestConnections(Long fromStationId, Long toStationId, LocalTime time, LocalDate date, Long limit) {
        return findMultipleEalriestConnections(fromStationId, toStationId, time, date, limit, 2);
    }

    @Transactional
    public List<MultiConnectionDto> findMultipleEalriestConnections(Long fromStationId, Long toStationId, LocalTime time, LocalDate date, Long limit, int maxTrains) {
        if (limit == null || limit < 1) {
            throw new IllegalArgumentException("Limit must be at least 1");
        }
        if (maxTrains < 1) {
            throw new IllegalArgumentException("maxTrains must be at least 1");
        }

        List<MultiConnectionDto> results = new ArrayList<>();
        LocalTime nextSearchTime = time;

        for (long i = 0; i < limit; i++) {
            MultiConnectionDto result = findEalriestConnection(fromStationId, toStationId, nextSearchTime, date, maxTrains);
            if (result == null) {
                break;
            }
            results.add(result);
            LocalTime departure = result.getDepartureTime();
            nextSearchTime = departure.plusMinutes(1);
        }

        return results;
    }

    public List<MultiConnectionDto> findMultipleEalriestConnections(Long fromStationId, Long toStationId, LocalTime time) {
        return findMultipleEalriestConnections(fromStationId, toStationId, time, LocalDate.now(), 5L, 2);
    }

    private List<Stop> findBoardableStops(long stationId, LocalTime notBefore, LocalDate date, int page) {
        Pageable pageable = PageRequest.of(page, 20, Sort.by(Sort.Direction.ASC, "departureTime"));
        List<Stop> stops = stopDAO.findByStationAndDateTime(stationId, date, notBefore, pageable);
        List<Stop> boardable = new ArrayList<>();
        for (Stop stop : stops) {
            LocalTime departureTime = stop.getDepartureTime();
            if (departureTime == null) {
                continue;
            }
            if (departureTime.isBefore(notBefore)) {
                continue;
            }
            if (!stop.isStopOnDate(date)) {
                continue;
            }
            boardable.add(stop);
        }
        return boardable;
    }

    // convenience overload using page 0
    private List<Stop> findBoardableStops(long stationId, LocalTime notBefore, LocalDate date) {
        return findBoardableStops(stationId, notBefore, date, 0);
    }

    private int findStopIndex(List<Stop> route, Stop stop) {
        for (int i = 0; i < route.size(); i++) {
            Stop candidate = route.get(i);
            if (candidate == stop
                    || (candidate.getLocalStationId() == stop.getLocalStationId()
                        && equalTimes(candidate.getArrivalTime(), stop.getArrivalTime())
                        && equalTimes(candidate.getDepartureTime(), stop.getDepartureTime()))) {
                return i;
            }
        }
        return -1;
    }

    private boolean equalTimes(LocalTime a, LocalTime b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.equals(b);
    }

    private static class SearchNode {
        private final long stationId;
        private final LocalDateTime arrival;
        private final ConnectionPath path;
        private final int page; // page index last loaded for this station

        public SearchNode(long stationId, LocalDateTime arrival, ConnectionPath path) {
            this(stationId, arrival, path, 0);
        }

        public SearchNode(long stationId, LocalDateTime arrival, ConnectionPath path, int page) {
            this.stationId = stationId;
            this.arrival = arrival;
            this.path = path;
            this.page = page;
        }
    }

    private static class StopPair {
        private final Stop mid;
        private final Stop dest;
        private final LocalDateTime midDateTime;
        private final LocalDateTime destDateTime;

        private StopPair(Stop mid, Stop dest, LocalDateTime midDateTime, LocalDateTime destDateTime) {
            this.mid = mid;
            this.dest = dest;
            this.midDateTime = midDateTime;
            this.destDateTime = destDateTime;
        }
    }

    private static class MidpointInfo {
        private final Stop firstDepartureStop;
        private final Stop midStopOnFirst;
        private final LocalDateTime arrivalAtMid;

        private MidpointInfo(Stop firstDepartureStop, Stop midStopOnFirst, LocalDateTime arrivalAtMid) {
            this.firstDepartureStop = firstDepartureStop;
            this.midStopOnFirst = midStopOnFirst;
            this.arrivalAtMid = arrivalAtMid;
        }
    }

    private static class ConnectionPath {
        private final List<Long> routeIds = new ArrayList<>();
        private final List<ConnectionStopDto> stops = new ArrayList<>();
        private Long startStationId;
        private LocalTime departureTime;
        private String departurePlatform;
        private String departureTrack;

        private Long endStationId;
        private LocalTime arrivalTime;
        private String arrivalPlatform;
        private String arrivalTrack;
        private final List<SegmentDto> segments = new ArrayList<>();

        private ConnectionPath(long startStationId) {
            this.startStationId = startStationId;
        }

        private ConnectionPath(ConnectionPath other) {
            this.routeIds.addAll(other.routeIds);
            this.stops.addAll(other.stops);
            this.startStationId = other.startStationId;
            this.departureTime = other.departureTime;
            this.departurePlatform = other.departurePlatform;
            this.departureTrack = other.departureTrack;
            this.endStationId = other.endStationId;
            this.arrivalTime = other.arrivalTime;
            this.arrivalPlatform = other.arrivalPlatform;
            this.arrivalTrack = other.arrivalTrack;
        }

        private void boardTrain(Stop departureStop) {
            long trainId = departureStop.getTrainId();

            boolean isNewTrain =
                    routeIds.isEmpty() ||
                    routeIds.get(routeIds.size() - 1) != trainId;

            if (isNewTrain) {
                routeIds.add(trainId);

                // START SEGMENTU
                segments.add(new SegmentDto(
                        trainId,
                        departureStop.getStation().getName(),
                        null,
                        departureStop.getDepartureTime(),
                        null,
                        departureStop.getPlatform(),
                        departureStop.getTrack()
                ));
            }

            if (departureTime == null) {
                departureTime = departureStop.getDepartureTime();
                departurePlatform = departureStop.getPlatform();
                departureTrack = departureStop.getTrack();
                startStationId = departureStop.getLocalStationId();
            }
            // record boarding/departure stop
            stops.add(new ConnectionStopDto(
                    departureStop.getLocalStationId(),
                    departureStop.getStation().getName(),
                    null,
                    departureStop.getDepartureTime(),
                    departureStop.getPlatform(),
                    departureStop.getTrack()
            ));
        }

        private boolean canBoard(Stop departureStop, int maxTrains) {
            if (routeIds.isEmpty()) {
                return maxTrains >= 1;
            }
            long trainId = departureStop.getTrainId();
            if (routeIds.get(routeIds.size() - 1) == trainId) {
                return true;
            }
            return routeIds.size() < maxTrains;
        }

        private void arriveAt(Stop arrivalStop) {
            endStationId = arrivalStop.getLocalStationId();

            arrivalTime = arrivalStop.getArrivalTime() != null
                    ? arrivalStop.getArrivalTime()
                    : arrivalStop.getDepartureTime();

            arrivalPlatform = arrivalStop.getPlatform();
            arrivalTrack = arrivalStop.getTrack();
            if (!segments.isEmpty()) {
                SegmentDto last = segments.get(segments.size() - 1);

                if (last.getToStation() == null) {
                    last.setToStation(arrivalStop.getStation().getName());
                    last.setArrivalTime(arrivalTime);
                }
            }
        }

        private ConnectionPath copy() {
            return new ConnectionPath(this);
        }

        private MultiConnectionDto toDto() {
            if (routeIds.size() < 2) {
                return null;
            }
            if (!segments.isEmpty()) {
                SegmentDto last = segments.get(segments.size() - 1);

                if (last.getToStation() == null && endStationId != null) {
                    last.setToStation("UNKNOWN"); // albo lookup po ID
                    last.setArrivalTime(arrivalTime);
                }
            }
            return new MultiConnectionDto(
                    new ArrayList<>(segments),
                    new ArrayList<>(routeIds),
                    startStationId,
                    departureTime,
                    departurePlatform,
                    departureTrack,
                    endStationId,
                    arrivalTime,
                    arrivalPlatform,
                    arrivalTrack,
                    new ArrayList<>(stops)
            );
        }
    }
}
