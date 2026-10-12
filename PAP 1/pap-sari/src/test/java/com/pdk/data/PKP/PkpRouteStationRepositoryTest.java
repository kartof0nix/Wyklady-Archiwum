package com.pdk.data.PKP;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = PkpTestApplication.class)
@ActiveProfiles("test")
@Transactional
class PkpRouteStationRepositoryTest {


    @Autowired
    private PkpRouteStationRepository routeRepository;

    @Autowired
    private PkpStationRepository stationRepository;

    @Test
    @DisplayName("CRUD PKP Route Station")
    void testRouteStationCrud() {

        PkpStation s1 = new PkpStation(101L,"Warszawa Centralna");
        PkpStation s2 = new PkpStation(102L,"Kraków Główny");

        stationRepository.save(s1);
        stationRepository.save(s2);

        PkpRouteStation r1 = new PkpRouteStation();
        r1.setStation(s1);
        r1.setOrderNumber(1);
        r1.setArrivalTrainNumber("IC 140");
        r1.setArrivalCommercialCategory("IC");
        r1.setArrivalTime(LocalTime.of(10, 15));

        r1.setDepartureTrainNumber("IC 140");
        r1.setDepartureCommercialCategory("IC");
        r1.setDeparturePlatform("2");
        r1.setDepartureTrack("3");
        r1.setDepartureTime(LocalTime.of(10, 20));

        PkpRouteStation r2 = new PkpRouteStation();
        r2.setStation(s2);
        r2.setOrderNumber(2);
        r2.setArrivalTrainNumber("IC 140");
        r2.setArrivalCommercialCategory("IC");
        r2.setArrivalTime(LocalTime.of(12, 30));

        routeRepository.save(r1);
        routeRepository.save(r2);

        List<PkpRouteStation> all = routeRepository.findAll();
        assertEquals(2, all.size());

        List<PkpRouteStation> byWarsaw =
                routeRepository.findByStation_Id(s1.getId());

        assertEquals(1, byWarsaw.size());
        assertEquals("IC 140", byWarsaw.get(0).getArrivalTrainNumber());

        PkpRouteStation loaded = routeRepository.findById(r1.getId())
                .orElseThrow();

        assertEquals(1, loaded.getOrderNumber());
        assertEquals("Warszawa Centralna", loaded.getStation().getName());

        loaded.setDeparturePlatform("5");
        routeRepository.save(loaded);

        PkpRouteStation updated = routeRepository.findById(r1.getId())
                .orElseThrow();

        assertEquals("5", updated.getDeparturePlatform());

        routeRepository.delete(r2);

        List<PkpRouteStation> afterDelete = routeRepository.findAll();
        assertEquals(1, afterDelete.size());
    }
}