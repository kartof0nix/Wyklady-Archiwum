package com.pdk.data.PKP;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = PkpTestApplication.class)
@ActiveProfiles("test")
@Transactional
class PkpScheduleRepositoryTest {

    @Autowired
    private PkpScheduleRepository scheduleRepository;

    @Autowired
    private PkpStationRepository stationRepository;

    @Test
    @DisplayName("CRUD PKP Schedule")
    void testScheduleCrud() {

        PkpStation station = new PkpStation(5001L, "Poznań Główny");
        stationRepository.save(station);

        PkpRouteStation rs = new PkpRouteStation();
        rs.setStation(station);
        rs.setOrderNumber(1);

        PkpRoute route = new PkpRoute();
        route.setScheduleId(2026L);
        route.setCarrierCode("KS");
        route.setStations(List.of(rs));
        route.setOperatingDates(List.of(LocalDate.parse("2026-03-23")));

        PkpSchedule schedule = new PkpSchedule();

        schedule.setGeneratedAt(ZonedDateTime.parse("2026-04-03T15:46:10Z"));
        schedule.setPeriodFrom(ZonedDateTime.parse("2026-03-23T00:00:00Z"));
        schedule.setPeriodTo(ZonedDateTime.parse("2026-03-23T23:59:59Z"));

        schedule.setRoutes(List.of(route));

        scheduleRepository.save(schedule);

        List<PkpSchedule> all = scheduleRepository.findAll();

        assertEquals(1, all.size());

        PkpSchedule loaded = all.get(0);

        assertEquals("KS", loaded.getRoutes().get(0).getCarrierCode());
        assertEquals(1, loaded.getRoutes().get(0).getStations().size());

        assertEquals("Poznań Główny",
                loaded.getRoutes().get(0).getStations().get(0).getStation().getName());

        scheduleRepository.delete(loaded);

        assertTrue(scheduleRepository.findAll().isEmpty());
    }
}