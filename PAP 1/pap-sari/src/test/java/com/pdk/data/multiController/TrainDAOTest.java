

package com.pdk.data.multiController;

import com.pdk.data.Base.Stop;
import com.pdk.data.Base.Train;
import com.pdk.data.CZ.CzRouteRepository;
import com.pdk.data.PKP.PkpRoute;
import com.pdk.data.PKP.PkpRouteRepository;
import com.pdk.data.PKP.PkpRouteStation;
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

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = DaoTestApplication.class)
@ActiveProfiles("test")
@Transactional
class TrainDAOTest {

    @Autowired
    private PkpRouteRepository routeRepository;

    @Autowired
    private PkpStationRepository stationRepository;

    @Autowired
    private CzRouteRepository czRouteRepository;
    @Test
    @DisplayName("TrainDAO maps PKP route to Base Train")
    void testTrainDaoFindsPkpRoute() {
        PkpStation station = new PkpStation(401L, "Wrocław Główny");
        stationRepository.save(station);

        PkpRoute route = new PkpRoute();
        route.setOrderId(500L);
        route.setCarrierCode("PKP");
        route.setCommercialCategorySymbol("IC");
        route.setNationalNumber("140");

        PkpRouteStation routeStop = new PkpRouteStation();
        routeStop.setStation(station);
        routeStop.setOrderNumber(1);
        routeStop.setDepartureTrainNumber("140");
        routeStop.setDeparturePlatform("2");
        routeStop.setDepartureTrack("1");
        routeStop.setDepartureTime(LocalTime.of(8, 30));

        route.addStation(routeStop);
        routeRepository.save(route);

        TrainDAO trainDAO = new TrainDAO(routeRepository, czRouteRepository);

        List<Train> trains = trainDAO.findAll();
        assertEquals(1, trains.size());

        Train train = trains.get(0);
        assertEquals("140", train.getName());
        assertEquals("140", train.getCode());
        assertEquals("PKPIC140", train.getFullName());
        assertEquals(1, train.getRoute().size());

        Stop stop = train.getRoute().get(0);
        assertEquals(401L, stop.getRemoteStationId());
        assertEquals("2", stop.getPlatform());
        assertEquals(LocalTime.of(8, 30), stop.getDepartureTime());
    }
}
