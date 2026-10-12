package com.pdk.data.multiController;

import com.pdk.data.CZ.CzStation;
import com.pdk.data.CZ.CzStationRepository;
import com.pdk.data.PKP.PkpStation;
import com.pdk.data.PKP.PkpStationRepository;
import com.pdk.data.Base.Station;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = DaoTestApplication.class)
@ActiveProfiles("test")
@Transactional
class StationDAOTest {

    @Autowired
    private PkpStationRepository pkpStationRepository;

    @Autowired
    private CzStationRepository czStationRepository;

    @Test
    @DisplayName("StationDAO returns PKP station as Base Station")
    void testStationDaoFindsPkpStation() {
        PkpStation pkpStation = new PkpStation(42L, "Warszawa Centralna");
        pkpStationRepository.save(pkpStation);

        CzStation czStation = new CzStation("cz-100", "Praga", null, null, null, null);
        czStationRepository.save(czStation);

        StationDAO stationDAO = new StationDAO(pkpStationRepository, czStationRepository);

        List<Station> allStations = stationDAO.findAll();
        assertTrue(allStations.stream().anyMatch(s -> "Warszawa Centralna".equals(s.getName())));
        assertTrue(allStations.stream().anyMatch(s -> "Praga".equals(s.getName())));

        List<Station> foundByName = stationDAO.findAllByNameContaining("Warszawa");
        assertEquals(1, foundByName.size());
        assertEquals(Station.PKP_ID_OFFSET + pkpStation.getId(), foundByName.get(0).getLocalId());

        Optional<Station> byId = stationDAO.findById(42L);
        assertTrue(byId.isPresent());
        assertEquals("Warszawa Centralna", byId.get().getName());
        assertEquals(Station.PKP_ID_OFFSET + pkpStation.getId(), byId.get().getLocalId());
    }
}
