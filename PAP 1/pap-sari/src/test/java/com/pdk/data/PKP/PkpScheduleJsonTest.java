package com.pdk.data.PKP;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.LocalTime;

@SpringBootTest(classes = PkpTestApplication.class)
@ActiveProfiles("test")
@Transactional
class PkpScheduleJsonTest {
    @Autowired
    private PkpScheduleRepository scheduleRepository;

    @Autowired
    private PkpStationRepository stationRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String JSON = """
    {
      "generatedAt": "2026-04-03T15:46:10.7522573Z",
      "period": {
        "from": "2026-03-23T00:00:00",
        "to": "2026-03-23T00:00:00"
      },
      "routes": [
        {
          "scheduleId": 2026,
          "orderId": 678327020,
          "trainOrderId": 403271586,
          "carrierCode": "KS",
          "nationalNumber": "44323",
          "commercialCategorySymbol": "Os",
          "operatingDates": ["2026-03-23"],
          "stations": [
            {
              "stationId": 76133,
              "orderNumber": 5,
              "arrivalCommercialCategory": "Os",
              "arrivalTrainNumber": "44323",
              "arrivalTime": "21:35:30",
              "departureCommercialCategory": "Os",
              "departureTrainNumber": "44323",
              "departurePlatform": "1",
              "departureTrack": "1",
              "departureTime": "21:36:00"
            }
          ]
        }
      ]
    }
    """;

    @Test
    void testJsonImport() throws Exception {

        PkpSchedule schedule = objectMapper.readValue(JSON, PkpSchedule.class);
        
        
        
        PkpStation dbStation = stationRepository.findByRemoteId(76133L).orElseGet(() -> {
          PkpStation s = new PkpStation(76133L, "Warszawa Centralna");
          return stationRepository.save(s);
        });
        schedule.getRoutes().forEach(route -> {

            assertEquals(2026L, route.getScheduleId());
            assertEquals(678327020L, route.getOrderId());
            assertEquals(403271586L, route.getTrainOrderId());
            assertEquals("KS", route.getCarrierCode());
            assertEquals("44323", route.getNationalNumber());
            assertEquals("Os", route.getCommercialCategorySymbol());

            assertEquals(1, route.getOperatingDates().size());
            assertEquals(LocalDate.of(2026, 3, 23), 
                route.getOperatingDates().get(0));

            route.getStations().forEach(rs -> {

                assertEquals(5, rs.getOrderNumber());
                assertEquals("Os", rs.getArrivalCommercialCategory());
                assertEquals("44323", rs.getArrivalTrainNumber());
                assertEquals(LocalTime.of(21, 35, 30), rs.getArrivalTime());
                assertEquals("Os", rs.getDepartureCommercialCategory());
                assertEquals("44323", rs.getDepartureTrainNumber());
                assertEquals("1", rs.getDeparturePlatform());
                assertEquals("1", rs.getDepartureTrack());
                assertEquals(LocalTime.of(21, 36, 0), rs.getDepartureTime());

                rs.setStation(dbStation);
            });
        });

        scheduleRepository.save(schedule);

        PkpSchedule loaded = scheduleRepository.findById(schedule.getId()).orElseThrow();

        assertNotNull(loaded.getGeneratedAt());

        PkpRoute route = loaded.getRoutes().get(0);
        assertEquals(2026L, route.getScheduleId());
        assertEquals(678327020L, route.getOrderId());

        PkpRouteStation rs = route.getStations().get(0);

        assertNotNull(rs.getStation());
        assertEquals(76133L, rs.getStation().getRemoteId());
        assertEquals("Warszawa Centralna", rs.getStation().getName());
    }
}