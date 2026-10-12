package com.pdk.data.PKP;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pdk.data.PKP.dto.PkpStationsDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

@SpringBootTest(classes = PkpTestApplication.class)
@ActiveProfiles("test")
@Transactional
class PkpStationJsonTest {

    @Autowired
    private PkpStationRepository stationRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String JSON = """
    {
      "stations": [
        {
          "id": 76133,
          "name": "Warszawa Centralna"
        },
        {
          "id": 81208,
          "name": "Dębica"
        },
        {
          "id": 49809,
          "name": "Dęblin"
        }
      ]
    }
    """;

    @Test
    void testJsonImport() throws Exception {

        // JSON → DTO (tak jak ScheduleJsonTest)
        PkpStationsDto response =
                objectMapper.readValue(JSON, PkpStationsDto.class);

        assertNotNull(response);
        assertEquals(3, response.getStations().size());

        // DTO → DB
        response.getStations().forEach(dto -> {

            PkpStation entity = new PkpStation();
            entity.setRemoteId(dto.getId());
            entity.setName(dto.getName());

            stationRepository.save(entity);
        });

        // verify DB
        List<PkpStation> all = stationRepository.findAll();
        assertEquals(3, all.size());

        PkpStation warszawa = stationRepository.findByRemoteId(76133L).orElseThrow();
        assertEquals("Warszawa Centralna", warszawa.getName());

        PkpStation debica = stationRepository.findByRemoteId(81208L).orElseThrow();
        assertEquals("Dębica", debica.getName());

        PkpStation deblin = stationRepository.findByRemoteId(49809L).orElseThrow();
        assertEquals("Dęblin", deblin.getName());
    }
}