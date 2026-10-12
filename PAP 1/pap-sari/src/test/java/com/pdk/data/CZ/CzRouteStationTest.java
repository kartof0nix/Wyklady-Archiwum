package com.pdk.data.CZ;

import com.pdk.data.Base.Station;
import com.pdk.data.Base.StationDto;
import com.pdk.data.Base.Stop;
import com.pdk.data.Base.StopDto;
import com.pdk.data.Base.Train;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class CzRouteStationTest {

    @Test
    void testCzRouteStationMappingFromSampleData() {
        CzStation station = new CzStation("785", "Praha hlavní nádraží", 50.088, 14.420, null, null);
        station.setId(10L);
        CzRoute route = new CzRoute();
        route.setId(19785L);

        CzRouteStation routeStation = new CzRouteStation();
        routeStation.setStation(station);
        routeStation.setRoute(route);
        routeStation.setOrderNumber(1);
        routeStation.setArrivalTime(LocalTime.of(8, 22));
        routeStation.setDepartureTime(LocalTime.of(8, 22));
        routeStation.setPlatform(null);
        routeStation.setPickupType(null);
        routeStation.setDropOffType(null);

        assertEquals(Train.CZ_ID_OFFSET + 19785L, routeStation.getTrainId());
        assertEquals(1, routeStation.getOrderNumber());
        assertEquals(LocalTime.of(8, 22), routeStation.getArrivalTime());
        assertEquals(LocalTime.of(8, 22), routeStation.getDepartureTime());
        assertNull(routeStation.getPlatform());
        assertNull(routeStation.getPickupType());
        assertNull(routeStation.getDropOffType());
        long expectedLocalId = station.getLocalId();
        assertEquals(expectedLocalId, routeStation.getLocalStationId());
        assertEquals(expectedLocalId, routeStation.getRemoteStationId());

        assertTrue(routeStation.getStation() instanceof Station);
        StationDto stationDto = routeStation.getStation().toDto();
        assertEquals("Praha hlavní nádraží", stationDto.getName());
        assertEquals(expectedLocalId, stationDto.getLocalId());

        Stop stopView = routeStation;
        StopDto stopDto = stopView.toDto();
        assertEquals(Train.CZ_ID_OFFSET + 19785L, stopDto.getTrainId());
        assertEquals(expectedLocalId, stopDto.getLocalStationId());
        assertEquals(expectedLocalId, stopDto.getRemoteStationId());
        assertEquals(LocalTime.of(8, 22), stopDto.getArrivalTime());
        assertEquals(LocalTime.of(8, 22), stopDto.getDepartureTime());
        assertNull(stopDto.getPlatform());
        assertEquals("", stopDto.getTrack());

        Station stopViewStation = stopView.getStation();
        assertEquals(stopViewStation.getLocalId(), station.getLocalId());
        assertEquals(stopViewStation.getName(), station.getName());
    }

    @Test
    void testSecondSampleRecordAndStationInheritance() {
        CzStation station = new CzStation("780", "Praha Masarykovo", null, null, null, null);
        station.setId(11L);
        CzRoute route = new CzRoute();
        route.setId(19785L);

        CzRouteStation routeStation = new CzRouteStation();
        routeStation.setStation(station);
        routeStation.setRoute(route);
        routeStation.setOrderNumber(2);
        routeStation.setArrivalTime(LocalTime.of(8, 24));
        routeStation.setDepartureTime(LocalTime.of(8, 24));

        assertEquals(2, routeStation.getOrderNumber());
        assertEquals(LocalTime.of(8, 24), routeStation.getArrivalTime());
        assertEquals(LocalTime.of(8, 24), routeStation.getDepartureTime());
        assertEquals(Train.CZ_ID_OFFSET + 19785L, routeStation.getTrainId());
        assertEquals(station.getLocalId(), routeStation.getLocalStationId());

        Station stationView = routeStation.getStation();
        assertEquals("Praha Masarykovo", stationView.getName());
        assertEquals(station.getLocalId(), stationView.getLocalId());

    }
}
