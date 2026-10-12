package com.pdk.data.PKP;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = PkpTestApplication.class)
@ActiveProfiles("test")
@Transactional
class PkpRouteRepositoryTest {

    @Autowired
    private PkpRouteRepository routeRepository;

    @Autowired
    private PkpStationRepository stationRepository;

    @Test
    @DisplayName("CRUD PKP Route")
    void testRouteCrud() {

        PkpStation s1 = new PkpStation(1001L, "Warszawa Centralna");
        PkpStation s2 = new PkpStation(1002L, "Kraków Główny");

        stationRepository.save(s1);
        stationRepository.save(s2);

        PkpRoute route = new PkpRoute();
        route.setScheduleId(2026L);
        route.setOrderId(111L);
        route.setTrainOrderId(222L);
        route.setCarrierCode("IC");
        route.setNationalNumber("44323");
        route.setCommercialCategorySymbol("Os");

        route.setOperatingDates(List.of(LocalDate.parse("2026-03-23"), LocalDate.parse("2026-03-24")));

        PkpRouteStation rs1 = new PkpRouteStation();
        rs1.setStation(s1);
        rs1.setOrderNumber(1);

        PkpRouteStation rs2 = new PkpRouteStation();
        rs2.setStation(s2);
        rs2.setOrderNumber(2);

        route.setStations(List.of(rs1, rs2));

        routeRepository.save(route);

        List<PkpRoute> all = routeRepository.findAll();
        assertEquals(1, all.size());

        PkpRoute loaded = all.get(0);

        assertEquals(2026L, loaded.getScheduleId());
        assertEquals("IC", loaded.getCarrierCode());

        assertEquals(2, loaded.getStations().size());

        assertTrue(loaded.getOperatingDates().contains(LocalDate.parse("2026-03-23")));
        assertTrue(loaded.getOperatingDates().contains(LocalDate.parse("2026-03-24")));

        PkpRouteStation first = loaded.getStations().stream()
                .filter(s -> s.getOrderNumber() == 1)
                .findFirst()
                .orElse(null);

        assertNotNull(first);
        assertEquals("Warszawa Centralna", first.getStation().getName());

        routeRepository.delete(loaded);

        assertTrue(routeRepository.findAll().isEmpty());
    }
}