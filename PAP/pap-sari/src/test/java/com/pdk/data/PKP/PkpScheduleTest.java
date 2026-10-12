package com.pdk.data.PKP;

import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PkpScheduleTest {

    @Test
    void testScheduleEntity() {

        PkpSchedule schedule = new PkpSchedule();

        ZonedDateTime generatedAt = ZonedDateTime.parse("2026-04-03T15:46:10.7522573Z");
        ZonedDateTime from = ZonedDateTime.parse("2026-03-23T00:00:00Z");
        ZonedDateTime to = ZonedDateTime.parse("2026-03-23T23:59:59Z");

        schedule.setGeneratedAt(generatedAt);
        schedule.setPeriodFrom(from);
        schedule.setPeriodTo(to);

        PkpStation station = new PkpStation(1001L, "Warszawa Centralna");

        PkpRouteStation rs = new PkpRouteStation();
        rs.setStation(station);
        rs.setOrderNumber(1);

        PkpRoute route = new PkpRoute();
        route.setScheduleId(2026L);
        route.setCarrierCode("IC");
        route.setStations(List.of(rs));

        schedule.setRoutes(List.of(route));

        assertEquals(generatedAt, schedule.getGeneratedAt());
        assertEquals(from, schedule.getPeriodFrom());
        assertEquals(to, schedule.getPeriodTo());

        assertEquals(1, schedule.getRoutes().size());
        assertEquals("IC", schedule.getRoutes().get(0).getCarrierCode());

        assertEquals(1, schedule.getRoutes().get(0).getStations().size());
        assertEquals("Warszawa Centralna",
                schedule.getRoutes().get(0).getStations().get(0).getStation().getName());
    }
}