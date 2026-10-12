package com.pdk.data.multiController;

import com.pdk.data.Base.MultiConnectionDto;
import com.pdk.data.Base.Stop;
import com.pdk.data.Base.Station;
import com.pdk.data.Base.Train;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConnectionEngineTest {

    private static final class TestStation implements Station {
        private final long localId;
        private final String name;

        public TestStation(long localId, String name) {
            this.localId = localId;
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public long getLocalId() {
            return localId;
        }

        @Override
        public Long getPkpId() {
            return null;
        }
    }

    private static final class TestTrain implements Train {
        private final long localId;
        private final String name;
        private final String code;
        private final String fullName;
        private final List<Stop> route;
        private final List<LocalDate> operatingDates;

        public TestTrain(long localId, String name, String code, String fullName, List<Stop> route, List<LocalDate> operatingDates) {
            this.localId = localId;
            this.name = name;
            this.code = code;
            this.fullName = fullName;
            this.route = route;
            this.operatingDates = operatingDates;
        }

        @Override
        public long getLocalId() {
            return localId;
        }

        @Override
        public List<Stop> getRoute() {
            return route;
        }

        @Override
        public List<LocalDate> getOperatingDates() {
            return operatingDates;
        }

        @Override
        public Boolean isOnDate(LocalDate date) {
            return operatingDates.contains(date);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String getFullName() {
            return fullName;
        }
    }

    private static final class TestStop implements Stop {
        private Train train;
        private final long localStationId;
        private final long remoteStationId;
        private final LocalTime arrivalTime;
        private final LocalTime departureTime;
        private final String platform;
        private final String track;
        private final Station station;

        public TestStop(long localStationId,
                        long remoteStationId,
                        LocalTime arrivalTime,
                        LocalTime departureTime,
                        String platform,
                        String track,
                        Station station) {
            this.localStationId = localStationId;
            this.remoteStationId = remoteStationId;
            this.arrivalTime = arrivalTime;
            this.departureTime = departureTime;
            this.platform = platform;
            this.track = track;
            this.station = station;
        }

        public void setTrain(Train train) {
            this.train = train;
        }

        @Override
        public long getTrainId() {
            return train.getLocalId();
        }

        @Override
        public Train getTrain() {
            return train;
        }

        @Override
        public long getLocalStationId() {
            return localStationId;
        }

        @Override
        public long getRemoteStationId() {
            return remoteStationId;
        }

        @Override
        public LocalTime getArrivalTime() {
            return arrivalTime;
        }

        @Override
        public LocalTime getDepartureTime() {
            return departureTime;
        }

        @Override
        public String getPlatform() {
            return platform;
        }

        @Override
        public String getTrack() {
            return track;
        }

        @Override
        public Station getStation() {
            return station;
        }
    }

    @Test
    void shouldFindEarliestConnectionUsingTransferAtMidStation() {
        long startStationId = 1L;
        long midStationId = 3L;
        long endStationId = 5L;
        LocalDate date = LocalDate.of(2026, 6, 15);

        TestStation startStation = new TestStation(startStationId, "Start");
        TestStation midStation = new TestStation(midStationId, "Mid");
        TestStation endStation = new TestStation(endStationId, "End");

        var firstLegStart = new TestStop(startStationId, startStationId, null, LocalTime.of(8, 5), "A", "1", startStation);
        var firstLegEnd = new TestStop(midStationId, midStationId, LocalTime.of(8, 35), null, "B", "2", midStation);
        var firstRoute = new ArrayList<Stop>(List.of(firstLegStart, firstLegEnd));
        TestTrain firstTrain = new TestTrain(101L, "Fast", "F1", "Fast 1", firstRoute, List.of(date));
        firstLegStart.setTrain(firstTrain);
        firstLegEnd.setTrain(firstTrain);

        var secondLegStart = new TestStop(midStationId, midStationId, null, LocalTime.of(8, 45), "C", "3", midStation);
        var secondLegEnd = new TestStop(endStationId, endStationId, LocalTime.of(9, 20), null, "D", "4", endStation);
        var secondRoute = new ArrayList<Stop>(List.of(secondLegStart, secondLegEnd));
        TestTrain secondTrain = new TestTrain(201L, "Branch", "B1", "Branch 1", secondRoute, List.of(date));
        secondLegStart.setTrain(secondTrain);
        secondLegEnd.setTrain(secondTrain);

        var directStart = new TestStop(startStationId, startStationId, null, LocalTime.of(8, 30), "E", "5", startStation);
        var directEnd = new TestStop(endStationId, endStationId, LocalTime.of(9, 30), null, "F", "6", endStation);
        var directRoute = new ArrayList<Stop>(List.of(directStart, directEnd));
        TestTrain directTrain = new TestTrain(301L, "Direct", "D1", "Direct 1", directRoute, List.of(date));
        directStart.setTrain(directTrain);
        directEnd.setTrain(directTrain);

        StopDAO stopDAO = new StopDAO(null, null) {
            @Override
            public List<Stop> findByStation(long Id) {
                if (Id == startStationId) {
                    return List.of(firstLegStart, directStart);
                }
                if (Id == midStationId) {
                    return List.of(secondLegStart);
                }
                return List.of();
            }

            @Override
            public List<Stop> findByStationAndDateTime(Long Id, LocalDate date, LocalTime time, org.springframework.data.domain.Pageable page) {
                if (Id == startStationId) {
                    return List.of(firstLegStart, directStart);
                }
                if (Id == midStationId) {
                    return List.of(secondLegStart);
                }
                return List.of();
            }

            @Override
            public List<Stop> findArrivalsByStationAndDateTime(Long Id, LocalDate date, LocalTime time, org.springframework.data.domain.Pageable page) {
                if (Id == endStationId) {
                    return List.of(secondLegEnd, directEnd);
                }
                return List.of();
            }
        };

        ConnectionEngine engine = new ConnectionEngine(stopDAO);
        MultiConnectionDto result = engine.findEalriestConnection(startStationId, endStationId, LocalTime.of(8, 0), date);

        assertNotNull(result);
        assertEquals(List.of(101L, 201L), result.getRouteIds());
        assertEquals(startStationId, result.getStartStationId());
        assertEquals(LocalTime.of(8, 5), result.getDepartureTime());
        assertEquals(endStationId, result.getEndStationId());
        assertEquals(LocalTime.of(9, 20), result.getArrivalTime());
        assertEquals("A", result.getDeparturePlatform());
        assertEquals("4", result.getArrivalTrack());

        // verify stops list contains board and arrival stops for both trains
        assertNotNull(result.getStops(), "Stops list must be present");
        // expected order: board first train, arrive first train, board second train, arrive second train
        assertEquals(4, result.getStops().size());
        assertEquals(startStationId, result.getStops().get(0).getStationId());
        assertEquals(LocalTime.of(8,5), result.getStops().get(0).getDepartureTime());
        assertEquals(midStationId, result.getStops().get(1).getStationId());
        assertEquals(LocalTime.of(8,35), result.getStops().get(1).getArrivalTime());
        assertEquals(midStationId, result.getStops().get(2).getStationId());
        assertEquals(LocalTime.of(8,45), result.getStops().get(2).getDepartureTime());
        assertEquals(endStationId, result.getStops().get(3).getStationId());
        assertEquals(LocalTime.of(9,20), result.getStops().get(3).getArrivalTime());
    }

    @Test
    void shouldSkipRoutesThatUseMoreThanAllowedTrains() {
        long startStationId = 1L;
        long midStationId = 2L;
        long mid2StationId = 3L;
        long endStationId = 4L;
        LocalDate date = LocalDate.of(2026, 6, 15);

        TestStation startStation = new TestStation(startStationId, "Start");
        TestStation midStation = new TestStation(midStationId, "Mid");
        TestStation mid2Station = new TestStation(mid2StationId, "Mid2");
        TestStation endStation = new TestStation(endStationId, "End");

        var firstLegStart = new TestStop(startStationId, startStationId, null, LocalTime.of(8, 0), "A", "1", startStation);
        var firstLegMid = new TestStop(midStationId, midStationId, LocalTime.of(8, 30), null, "B", "2", midStation);
        var firstRoute = new ArrayList<Stop>(List.of(firstLegStart, firstLegMid));
        TestTrain firstTrain = new TestTrain(101L, "First", "F1", "First 1", firstRoute, List.of(date));
        firstLegStart.setTrain(firstTrain);
        firstLegMid.setTrain(firstTrain);

        var secondLegStart = new TestStop(midStationId, midStationId, null, LocalTime.of(8, 40), "C", "3", midStation);
        var secondLegMid = new TestStop(mid2StationId, mid2StationId, LocalTime.of(9, 10), null, "D", "4", mid2Station);
        var secondRoute = new ArrayList<Stop>(List.of(secondLegStart, secondLegMid));
        TestTrain secondTrain = new TestTrain(201L, "Second", "S1", "Second 1", secondRoute, List.of(date));
        secondLegStart.setTrain(secondTrain);
        secondLegMid.setTrain(secondTrain);

        var thirdLegStart = new TestStop(mid2StationId, mid2StationId, null, LocalTime.of(9, 20), "E", "5", mid2Station);
        var thirdLegEnd = new TestStop(endStationId, endStationId, LocalTime.of(9, 50), null, "F", "6", endStation);
        var thirdRoute = new ArrayList<Stop>(List.of(thirdLegStart, thirdLegEnd));
        TestTrain thirdTrain = new TestTrain(301L, "Third", "T1", "Third 1", thirdRoute, List.of(date));
        thirdLegStart.setTrain(thirdTrain);
        thirdLegEnd.setTrain(thirdTrain);

        StopDAO stopDAO = new StopDAO(null, null) {
            @Override
            public List<Stop> findByStation(long Id) {
                if (Id == startStationId) {
                    return List.of(firstLegStart);
                }
                if (Id == midStationId) {
                    return List.of(secondLegStart);
                }
                if (Id == mid2StationId) {
                    return List.of(thirdLegStart);
                }
                return List.of();
            }
        };

        ConnectionEngine engine = new ConnectionEngine(stopDAO);
        MultiConnectionDto result = engine.findEalriestConnection(startStationId, endStationId, LocalTime.of(8, 0), date, 2);

        assertNull(result);
    }

    @Test
    void shouldFindMultipleEarliestConnectionsInSequence() {
        long startStationId = 1L;
        long endStationId = 5L;
        LocalDate date = LocalDate.of(2026, 6, 15);

        TestStation startStation = new TestStation(startStationId, "Start");
        TestStation endStation = new TestStation(endStationId, "End");

        var earlyDepartureStart = new TestStop(startStationId, startStationId, null, LocalTime.of(8, 10), "A", "1", startStation);
        var earlyDepartureEnd = new TestStop(endStationId, endStationId, LocalTime.of(9, 0), null, "B", "2", endStation);
        var earlyRoute = new ArrayList<Stop>(List.of(earlyDepartureStart, earlyDepartureEnd));
        TestTrain earlyTrain = new TestTrain(401L, "Early", "E1", "Early 1", earlyRoute, List.of(date));
        earlyDepartureStart.setTrain(earlyTrain);
        earlyDepartureEnd.setTrain(earlyTrain);

        var laterDepartureStart = new TestStop(startStationId, startStationId, null, LocalTime.of(8, 20), "C", "3", startStation);
        var laterDepartureEnd = new TestStop(endStationId, endStationId, LocalTime.of(9, 10), null, "D", "4", endStation);
        var laterRoute = new ArrayList<Stop>(List.of(laterDepartureStart, laterDepartureEnd));
        TestTrain laterTrain = new TestTrain(402L, "Later", "L1", "Later 1", laterRoute, List.of(date));
        laterDepartureStart.setTrain(laterTrain);
        laterDepartureEnd.setTrain(laterTrain);

        StopDAO stopDAO = new StopDAO(null, null) {
            @Override
            public List<Stop> findByStation(long Id) {
                if (Id == startStationId) {
                    return List.of(earlyDepartureStart, laterDepartureStart);
                }
                return List.of();
            }
        };

        ConnectionEngine engine = new ConnectionEngine(stopDAO);
        List<MultiConnectionDto> results = engine.findMultipleEalriestConnections(startStationId, endStationId, LocalTime.of(8, 0), date, 2L);

        assertNotNull(results);
        assertEquals(2, results.size());
        assertEquals(LocalTime.of(8, 10), results.get(0).getDepartureTime());
        assertEquals(LocalTime.of(8, 20), results.get(1).getDepartureTime());
        assertEquals(List.of(401L), results.get(0).getRouteIds());
        assertEquals(List.of(402L), results.get(1).getRouteIds());
    }
}
