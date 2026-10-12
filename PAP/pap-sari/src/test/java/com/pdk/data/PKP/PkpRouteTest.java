package com.pdk.data.PKP;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PkpRouteTest {

    @Test
    void testRouteEntity() {

        PkpRoute route = new PkpRoute();

        route.setScheduleId(2026L);
        route.setOrderId(123L);
        route.setTrainOrderId(456L);

        route.setCarrierCode("KS");
        route.setNationalNumber("44323");
        route.setCommercialCategorySymbol("Os");

        route.setOperatingDates(List.of(LocalDate.parse("2026-03-23")));

        PkpStation station = new PkpStation(10L, "Test Station");

        PkpRouteStation rs = new PkpRouteStation();
        rs.setStation(station);
        rs.setOrderNumber(1);

        route.setStations(List.of(rs));

        assertEquals(2026L, route.getScheduleId());
        assertEquals("KS", route.getCarrierCode());

        assertEquals(1, route.getStations().size());
        assertEquals("Test Station", route.getStations().get(0).getStation().getName());

        assertTrue(route.getOperatingDates().contains(LocalDate.parse("2026-03-23")));
    }
}