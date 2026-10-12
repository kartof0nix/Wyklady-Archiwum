package com.pdk.data.multiController;

import com.pdk.data.Base.Train;
import com.pdk.data.Base.TrainDto;
import com.pdk.data.PKP.PkpRoute;
import com.pdk.data.PKP.PkpRouteStation;
import com.pdk.data.PKP.PkpStation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TrainControllerTest {

    private static class StubTrainDAO extends TrainDAO {

        private List<Train> all = List.of();
        private Optional<Train> maybe = Optional.empty();

        public StubTrainDAO() {
            super(null, null);
        }

        public void setAll(List<Train> all) {
            this.all = all;
        }

        public void setMaybe(Optional<Train> maybe) {
            this.maybe = maybe;
        }

        @Override
        public List<Train> findAll() {
            return all;
        }

        @Override
        public Optional<Train> findById(Long id) {
            return maybe;
        }
    }

    private StubTrainDAO trainDAO;
    private TrainController controller;

    @BeforeEach
    void setUp() {
        trainDAO = new StubTrainDAO();
        controller = new TrainController(trainDAO);
    }

    @Test
    void getAll_returnsRouteDtosForExistingTrains() {
        PkpStation station = new PkpStation(100L, "Central");

        PkpRouteStation routeStation = new PkpRouteStation();
        routeStation.setId(1L);
        routeStation.setStation(station);
        routeStation.setDepartureTrainNumber("123");
        routeStation.setDeparturePlatform("A");
        routeStation.setDepartureTrack("1");
        routeStation.setDepartureTime(LocalTime.of(9, 15));

        PkpRoute route = new PkpRoute();
        route.setOrderId(42L);
        route.setCarrierCode("PKP");
        route.setCommercialCategorySymbol("IC");
        route.setNationalNumber("123");
        route.addStation(routeStation);
        route.setId(1L);

        trainDAO.setAll(List.of(route));

        List<TrainDto> result = controller.getAll();

        assertNotNull(result, "Expected non-null train list");
        assertEquals(1, result.size(), "Expected one train DTO");

        TrainDto dto = result.get(0);

        assertEquals(1L, dto.getLocalId());
        assertEquals("123", dto.getName());
        assertEquals("123", dto.getCode());
        assertEquals("PKPIC123", dto.getFullName());

        assertNotNull(dto.getRoute(), "Expected train route to be mapped");
        assertEquals(1, dto.getRoute().size());

        assertEquals(100L, dto.getRoute().get(0).getRemoteStationId());
        assertEquals("A", dto.getRoute().get(0).getPlatform());
        assertEquals("1", dto.getRoute().get(0).getTrack());
        assertEquals(LocalTime.of(9, 15),
                dto.getRoute().get(0).getDepartureTime());
    }

    @Test
    void getById_returnsTrainDtoWhenFound() {
        PkpStation station = new PkpStation(200L, "East Station");

        PkpRouteStation routeStation = new PkpRouteStation();
        routeStation.setId(1L);
        routeStation.setStation(station);
        routeStation.setDepartureTrainNumber("456");
        routeStation.setDeparturePlatform("B");
        routeStation.setDepartureTrack("2");
        routeStation.setDepartureTime(LocalTime.of(14, 30));

        PkpRoute route = new PkpRoute();
        route.setOrderId(77L);
        route.setCarrierCode("PKP");
        route.setCommercialCategorySymbol("TLK");
        route.setNationalNumber("456");
        route.addStation(routeStation);
        route.setId(2L);
        trainDAO.setMaybe(Optional.of(route));

        TrainDto dto = controller.getById(2L);

        assertNotNull(dto, "Expected train DTO when the route exists");

        assertEquals(2L, dto.getLocalId());
        assertEquals("456", dto.getName());
        assertEquals("PKPTLK456", dto.getFullName());

        assertEquals(1, dto.getRoute().size());
        assertEquals(200L, dto.getRoute().get(0).getRemoteStationId());
        assertEquals("B", dto.getRoute().get(0).getPlatform());
        assertEquals("2", dto.getRoute().get(0).getTrack());
        assertEquals(LocalTime.of(14, 30),
                dto.getRoute().get(0).getDepartureTime());
    }

    @Test
    void getById_returnsNullWhenTrainNotFound() {
        trainDAO.setMaybe(Optional.empty());

        assertNull(
                controller.getById(999L),
                "Expected null when train is missing"
        );
    }
}