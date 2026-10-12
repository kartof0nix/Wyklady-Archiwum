package com.pdk.data.PKP;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class PkpRouteStationTest {

    @Test
    void testEntityLogic() {

        PkpStation station = new PkpStation(2001L, "Poznań Główny");

        PkpRouteStation route = new PkpRouteStation();

        route.setStation(station);
        route.setOrderNumber(3);

        route.setArrivalCommercialCategory("IC");
        route.setArrivalTrainNumber("IC 123");

        LocalTime arrival = LocalTime.of(14, 30, 0);
        route.setArrivalTime(arrival);

        route.setDepartureCommercialCategory("IC");
        route.setDepartureTrainNumber("IC 123");
        route.setDeparturePlatform("1");
        route.setDepartureTrack("2");

        LocalTime departure = LocalTime.of(14, 35, 0);
        route.setDepartureTime(departure);

        assertEquals(station, route.getStation());
        assertEquals(3, route.getOrderNumber());

        assertEquals("IC", route.getArrivalCommercialCategory());
        assertEquals("IC 123", route.getArrivalTrainNumber());

        assertEquals(arrival, route.getArrivalTime());
        assertEquals(departure, route.getDepartureTime());

        assertEquals("1", route.getDeparturePlatform());
        assertEquals("2", route.getDepartureTrack());
    }
}