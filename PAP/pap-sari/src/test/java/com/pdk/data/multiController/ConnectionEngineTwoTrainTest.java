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

class ConnectionEngineTwoTrainTest {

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

        @Override
        public Boolean isStopOnDate(LocalDate date) {
            // keep conservative: return true
            return Boolean.TRUE;
        }
    }

    @Test
    void shouldFindEarliestTwoTrainConnection() {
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
            public List<Stop> findByStationAndDateTime(Long Id, LocalDate d, LocalTime t, org.springframework.data.domain.Pageable page) {
                if (Id == startStationId) {
                    // origin departures
                    return List.of(firstLegStart, directStart);
                }
                return List.of();
            }

            @Override
            public List<Stop> findArrivalsByStationAndDateTime(Long Id, LocalDate d, LocalTime t, org.springframework.data.domain.Pageable page) {
                if (Id == endStationId) {
                    // destination arrivals (second train's dest stop)
                    return List.of(secondLegEnd);
                }
                return List.of();
            }
        };

        ConnectionEngine engine = new ConnectionEngine(stopDAO);
        MultiConnectionDto result = engine.findEalriestTwoTrainConnection(startStationId, endStationId, LocalTime.of(8, 0), date);

        assertNotNull(result);
        assertEquals(List.of(101L, 201L), result.getRouteIds());
        assertEquals(startStationId, result.getStartStationId());
        assertEquals(LocalTime.of(8, 5), result.getDepartureTime());
        assertEquals(endStationId, result.getEndStationId());
        assertEquals(LocalTime.of(9, 20), result.getArrivalTime());
    }

    @Test
    void shouldReturnNullWhenNoTwoTrainConnectionExists() {
        long startStationId = 10L;
        long endStationId = 20L;
        LocalDate date = LocalDate.of(2026, 6, 15);

        StopDAO stopDAO = new StopDAO(null, null) {
            @Override
            public List<Stop> findByStationAndDateTime(Long Id, LocalDate d, LocalTime t, org.springframework.data.domain.Pageable page) {
                return List.of();
            }

            @Override
            public List<Stop> findArrivalsByStationAndDateTime(Long Id, LocalDate d, LocalTime t, org.springframework.data.domain.Pageable page) {
                return List.of();
            }
        };

        ConnectionEngine engine = new ConnectionEngine(stopDAO);
        MultiConnectionDto result = engine.findEalriestTwoTrainConnection(startStationId, endStationId, LocalTime.of(8, 0), date);
        assertNull(result);
    }

    @Test
    void shouldHandleDestinationArrivalsPagedWhenOriginHasRareTrains() {
        long startStationId = 1L;
        long midStationId = 3L;
        long endStationId = 5L;
        LocalDate date = LocalDate.of(2026, 6, 15);

        TestStation startStation = new TestStation(startStationId, "Start");
        TestStation midStation = new TestStation(midStationId, "Mid");
        TestStation endStation = new TestStation(endStationId, "End");

        // Origin has a rare departure: departs 10:00, arrives mid at 11:00
        var firstLegStart = new TestStop(startStationId, startStationId, null, LocalTime.of(10, 0), "A", "1", startStation);
        var firstLegEnd = new TestStop(midStationId, midStationId, LocalTime.of(11, 0), null, "B", "2", midStation);
        var firstRoute = new ArrayList<Stop>(List.of(firstLegStart, firstLegEnd));
        TestTrain firstTrain = new TestTrain(701L, "Rare", "R1", "Rare 1", firstRoute, List.of(date));
        firstLegStart.setTrain(firstTrain);
        firstLegEnd.setTrain(firstTrain);

        // Destination page 0: early arrival (too early to catch)
        var earlyMidOnSecond = new TestStop(midStationId, midStationId, null, LocalTime.of(9, 30), "C", "3", midStation);
        var earlyDest = new TestStop(endStationId, endStationId, LocalTime.of(9, 50), null, "D", "4", endStation);
        var earlyRoute = new ArrayList<Stop>(List.of(earlyMidOnSecond, earlyDest));
        TestTrain earlyTrain = new TestTrain(801L, "Early", "E1", "Early 1", earlyRoute, List.of(date));
        earlyMidOnSecond.setTrain(earlyTrain);
        earlyDest.setTrain(earlyTrain);

        // Destination page 1: later arrival which is catchable
        var lateMidOnSecond = new TestStop(midStationId, midStationId, null, LocalTime.of(11, 5), "E", "5", midStation);
        var lateDest = new TestStop(endStationId, endStationId, LocalTime.of(11, 30), null, "F", "6", endStation);
        var lateRoute = new ArrayList<Stop>(List.of(lateMidOnSecond, lateDest));
        TestTrain lateTrain = new TestTrain(802L, "Late", "L1", "Late 1", lateRoute, List.of(date));
        lateMidOnSecond.setTrain(lateTrain);
        lateDest.setTrain(lateTrain);

        StopDAO stopDAO = new StopDAO(null, null) {
            @Override
            public List<Stop> findByStationAndDateTime(Long Id, LocalDate d, LocalTime t, org.springframework.data.domain.Pageable page) {
                if (Id == startStationId) {
                    return List.of(firstLegStart);
                }
                return List.of();
            }

            @Override
            public List<Stop> findArrivalsByStationAndDateTime(Long Id, LocalDate d, LocalTime t, org.springframework.data.domain.Pageable page) {
                // simulate time-window paging: return early arrivals when requesting starting at 09:00,
                // and later arrivals when requesting starting after 09:50
                if (Id == endStationId) {
                    if (t.isBefore(LocalTime.of(9, 51))) {
                        return List.of(earlyDest);
                    } else {
                        return List.of(lateDest);
                    }
                }
                return List.of();
            }
        };

        ConnectionEngine engine = new ConnectionEngine(stopDAO);
        MultiConnectionDto result = engine.findEalriestTwoTrainConnection(startStationId, endStationId, LocalTime.of(9, 0), date);

        assertNotNull(result, "Engine should find a connection by paging destination arrivals");
        assertEquals(List.of(701L, 802L), result.getRouteIds());
        assertEquals(LocalTime.of(11, 30), result.getArrivalTime());
    }
}

