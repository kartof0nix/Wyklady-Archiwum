package com.pdk.data.multiController;

import com.pdk.data.Base.Station;
import com.pdk.data.Base.Stop;
import com.pdk.data.Base.Train;
import com.pdk.data.CZ.CzRoute;
import com.pdk.data.CZ.CzRouteRepository;
import com.pdk.data.CZ.CzRouteStation;
import com.pdk.data.CZ.CzRouteStationRepository;
import com.pdk.data.CZ.CzStation;
import com.pdk.data.CZ.CzStationRepository;
import com.pdk.data.PKP.PkpRouteStation;
import com.pdk.data.PKP.PkpRouteStationRepository;
import com.pdk.data.PKP.PkpStation;
import com.pdk.data.PKP.PkpStationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = DaoTestApplication.class)
@ActiveProfiles("test")
@Transactional
class StopDAOTest {

    @Autowired
    private PkpRouteStationRepository routeStationRepository;
    @Autowired
    private CzRouteStationRepository czRouteStationRepository;

    @Autowired
    private PkpStationRepository stationRepository;

    @Autowired
    private CzStationRepository czStationRepository;

    @Autowired 
    private CzRouteRepository czRouteRepository;

    @Test
    @DisplayName("StopDAO maps PKP route station to Base Stop")
    @Transactional

    void testStopDaoFindsPkpRouteStation() {
        PkpStation station = new PkpStation(300L, "Gdańsk Główny");
        stationRepository.save(station);

        PkpRouteStation routeStation = new PkpRouteStation();
        routeStation.setStation(station);
        routeStation.setOrderNumber(1);
        routeStation.setDepartureTrainNumber("140");
        routeStation.setDeparturePlatform("4");
        routeStation.setDepartureTrack("5");
        routeStation.setDepartureTime(LocalTime.of(9, 0));

        routeStationRepository.save(routeStation);

        StopDAO stopDAO = new StopDAO(routeStationRepository, czRouteStationRepository);

        List<Stop> allStops = stopDAO.findAll();
        assertEquals(1, allStops.size());
        Stop stop = allStops.get(0);
        assertEquals(300L, stop.getRemoteStationId());
        assertEquals("4", stop.getPlatform());
        assertEquals(LocalTime.of(9, 0), stop.getDepartureTime());

        Optional<Stop> byId = stopDAO.findById(routeStation.getId());
        assertTrue(byId.isPresent());
        assertEquals(300L, byId.get().getRemoteStationId());

        List<Stop> byStation = stopDAO.findByStation(station.getId());
        assertEquals(1, byStation.size());
        assertEquals(station.getId() + Station.PKP_ID_OFFSET, byStation.get(0).getLocalStationId());
    }

    @Test
    @DisplayName("StopDAO maps CZ route station to Base Stop")
    @Transactional
    void testStopDaoFindsCzRouteStation() {
        CzStation station = new CzStation("785", "Praha Hlavní", 50.088, 14.420, null, null);
        czStationRepository.save(station);

        CzRoute route = new CzRoute();
        route = czRouteRepository.save(route);
        Long expectedId = route.getId();

        CzRouteStation routeStation = new CzRouteStation();
        routeStation.setStation(station);
        routeStation.setRoute(route);
        routeStation.setOrderNumber(11);
        routeStation.setArrivalTime(LocalTime.of(8, 22));
        routeStation.setDepartureTime(LocalTime.of(8, 22));
        routeStation.setPlatform(null);
        routeStation.setPickupType(null);
        routeStation.setDropOffType(null);

        czRouteStationRepository.save(routeStation);

        StopDAO stopDAO = new StopDAO(routeStationRepository, czRouteStationRepository);

        List<Stop> allStops = stopDAO.findAll();
        assertEquals(1, allStops.size());

        Stop stop = allStops.get(0);
        assertEquals(expectedId + Train.CZ_ID_OFFSET, stop.getTrainId()); // ID is ALWAYS generated
        assertEquals(station.getLocalId(), stop.getLocalStationId());
        assertEquals(station.getLocalId(), stop.getRemoteStationId());
        assertEquals(LocalTime.of(8, 22), stop.getArrivalTime());
        assertEquals(LocalTime.of(8, 22), stop.getDepartureTime());
        assertNull(stop.getPlatform());
        assertEquals("", stop.getTrack());

        assertNotNull(stop.getStation());
        assertTrue(stop.getStation() instanceof com.pdk.data.Base.Station);
        assertEquals(station.getName(), stop.getStation().getName());
        assertEquals(station.getLocalId(), stop.getStation().getLocalId());

        List<Stop> byStation = stopDAO.findByStation(station.getLocalId());
        assertEquals(1, byStation.size());
        assertEquals(station.getLocalId(), byStation.get(0).getLocalStationId());
        assertEquals("Praha Hlavní", byStation.get(0).getStation().getName());
    }
}
