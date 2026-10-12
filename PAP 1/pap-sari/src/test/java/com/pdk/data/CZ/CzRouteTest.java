package com.pdk.data.CZ;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;

import com.pdk.data.Base.Train;
import org.junit.jupiter.api.Test;

class CzRouteTest {

    @Test
    void testCzRouteWithStations() throws Exception {
        // Create stations
        CzStation station984 = new CzStation();
        station984.setRemoteId("CISJR:5453863|CRZ:1072|IBNR:5400194|PLC:CZ53863|SR70:538637|UIC:5453863");
        station984.setName("Ústí nad Orlicí");
        station984.setLatitude(49.971066);
        station984.setLongitude(16.378271);

        CzStation station843 = new CzStation();
        station843.setRemoteId("CISJR:5453390|CRZ:906|IBNR:5400874|PLC:CZ53390|SR70:533901|UIC:5453390");
        station843.setName("Dolní Libchavy");
        station843.setLatitude(49.989384);
        station843.setLongitude(16.397095);

        // Create calendar
        CzCalendar calendar = new CzCalendar();
        calendar.setServiceId("SC01287.S0");
        calendar.setStartDate(LocalDate.parse("2025-12-14"));
        calendar.setEndDate(LocalDate.parse("2026-12-12"));

        // Create route
        CzRoute route = new CzRoute();
        route.setRouteId("R8850.709d9266");
        route.setServiceId("SC01287.S0");
        route.setTripId("2025-12-14_2026-12-12.R8850.709d9266.KADR:7153|PTI_PA:PA/54/KT----29974A/0/2026|PTI_TR:TR/3725/--7153001170/0/2026");
        route.setCalendar(calendar);

        // Create and add route stations
        CzRouteStation station1 = new CzRouteStation();
        station1.setOrderNumber(1);
        station1.setArrivalTime(LocalTime.of(9, 42, 0));
        station1.setDepartureTime(LocalTime.of(9, 42, 0));
        station1.setStation(station984);
        route.getStations().add(station1);

        CzRouteStation station2 = new CzRouteStation();
        station2.setOrderNumber(2);
        station2.setArrivalTime(LocalTime.of(9, 45, 0));
        station2.setDepartureTime(LocalTime.of(9, 45, 0));
        station2.setStation(station843);
        route.getStations().add(station2);

        // Verify route data
        assertEquals("R8850.709d9266", route.getRouteId());
        assertEquals("SC01287.S0", route.getServiceId());
        assertEquals("2025-12-14_2026-12-12.R8850.709d9266.KADR:7153|PTI_PA:PA/54/KT----29974A/0/2026|PTI_TR:TR/3725/--7153001170/0/2026", 
                    route.getTripId());

        assertNotNull(route.getCalendar());
        assertEquals("SC01287.S0", route.getCalendar().getServiceId());

        assertEquals(2, route.getStations().size());

        CzRouteStation rs1 = route.getStations().get(0);
        assertEquals(1, rs1.getOrderNumber());
        assertEquals(LocalTime.of(9, 42, 0), rs1.getArrivalTime());
        assertEquals(LocalTime.of(9, 42, 0), rs1.getDepartureTime());
        assertEquals("Ústí nad Orlicí", rs1.getStation().getName());

        CzRouteStation rs2 = route.getStations().get(1);
        assertEquals(2, rs2.getOrderNumber());
        assertEquals(LocalTime.of(9, 45, 0), rs2.getArrivalTime());
        assertEquals(LocalTime.of(9, 45, 0), rs2.getDepartureTime());
        assertEquals("Dolní Libchavy", rs2.getStation().getName());
    }

    @Test
    void testCzRouteGetName() {
        CzRoute route = new CzRoute();
        route.setRouteLongName("Express Route");
        assertEquals("Express Route", route.getName());
    }

    @Test
    void testCzRouteGetCode() {
        CzRoute route = new CzRoute();
        route.setRouteShortName("EX1");
        assertEquals("EX1", route.getCode());
    }

    @Test
    void testCzRouteGetFullName() {
        CzRoute route = new CzRoute();
        route.setRouteLongName("Express Route");
        assertEquals("Express Route", route.getFullName());
    }
    public static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(CzRouteTest.class);

    @Test
    void testCzRouteCanBeUsedAsTrain() {

        CzCalendar calendar = new CzCalendar();
        calendar.setServiceId("SC01287.S0");
        calendar.setStartDate(LocalDate.parse("2025-12-14"));
        calendar.setEndDate(LocalDate.parse("2026-12-12"));
        calendar.setWednesday(true);

        CzRoute route = new CzRoute();
        route.setRouteLongName("Express Route");
        route.setRouteShortName("EX1");
        route.setCalendar(calendar);

        Train train = route;

        assertSame(route, train);
        assertEquals("Express Route", train.getName());
        assertEquals("EX1", train.getCode());
        assertEquals("Express Route", train.getFullName());
        assertNotNull(train.getRoute());
        assertTrue(train.getRoute().isEmpty());
        assertTrue(train.isOnDate(LocalDate.of(2026, 05, 27)));
        assertFalse(train.isOnDate(LocalDate.of(2026, 05, 28)));
        assertFalse(train.isOnDate(LocalDate.of(2027, 06, 01)));

        // Test that getOperatingDates returns correct dates based on calendar settings
        var dates = train.getOperatingDates();
        assertTrue(dates.contains(LocalDate.of(2025, 12, 17))); // Wednesday
        assertFalse(dates.contains(LocalDate.of(2025, 12, 18))); // Thursday
        assertFalse(dates.contains(LocalDate.of(2025, 12, 19))); // Friday
    }

    @Test
    void testStopIsOnDateForOvernightFridayService() {
        CzCalendar calendar = new CzCalendar();
        calendar.setServiceId("FRI_ONLY");
        calendar.setStartDate(LocalDate.of(2026, 5, 1));
        calendar.setEndDate(LocalDate.of(2026, 5, 31));
        calendar.setFriday(true);

        CzRoute route = new CzRoute();
        route.setRouteLongName("Night Freight");
        route.setRouteShortName("NF1");
        route.setCalendar(calendar);

        CzStation stationA = new CzStation();
        stationA.setName("Start Station");

        CzStation stationB = new CzStation();
        stationB.setName("Overnight Station");

        CzRouteStation firstStop = new CzRouteStation();
        firstStop.setOrderNumber(1);
        firstStop.setArrivalTime(LocalTime.of(23, 0));
        firstStop.setDepartureTime(LocalTime.of(23, 0));
        firstStop.setStation(stationA);
        firstStop.setRoute(route);

        CzRouteStation secondStop = new CzRouteStation();
        secondStop.setOrderNumber(2);
        secondStop.setArrivalTime(LocalTime.of(1, 0));
        secondStop.setDepartureTime(LocalTime.of(1, 0));
        secondStop.setStation(stationB);
        secondStop.setRoute(route);

        
        route.getStations().add(firstStop);
        route.getStations().add(secondStop);
        // LOG.info("Route has first stop at" + route.getStations().get(0));
        // LOG.info("Route has second stop at" + route.getStations().get(1));

        LocalDate friday = LocalDate.of(2026, 5, 29); // Friday
        LocalDate saturday = LocalDate.of(2026, 5, 30); // Saturday

        assertTrue(firstStop.isStopOnDate(friday));
        assertFalse(firstStop.isStopOnDate(saturday));
        assertTrue(secondStop.isStopOnDate(saturday));
        assertFalse(secondStop.isStopOnDate(friday));
    }
}

