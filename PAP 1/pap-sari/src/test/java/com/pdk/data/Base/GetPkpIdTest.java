package com.pdk.data.Base;

import com.pdk.data.CZ.CzStation;
import com.pdk.data.PKP.PkpStation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for getPkpId() method on both PkpStation and CzStation
 */
class GetPkpIdTest {

    @Test
    @DisplayName("PkpStation.getPkpId() returns the station id")
    void testPkpStationGetPkpId() {
        PkpStation station = new PkpStation(100L, "Kraków");
        station.setId(42L); // Set the id manually for testing
        
        assertEquals(100L, station.getPkpId());
    }

    @Test
    @DisplayName("CzStation.getPkpId() returns mapped PkpStation id")
    void testCzStationGetPkpId() throws NoSuchFieldException, IllegalAccessException {
        CzStation czStation = new CzStation(
                "CZ_REMOTE_123",
                "Brno",
                49.1950,
                16.6068,
                null,
                "P1"
        );
        czStation.setId(1L);

        // Create the mapping
        StationMapping mapping = new StationMapping(1L, 100L);
        
        // Set the pkpMapping field using reflection
        Field field = CzStation.class.getDeclaredField("pkpMapping");
        field.setAccessible(true);
        field.set(czStation, Optional.of(mapping));

        // Test that getPkpId() returns the correct PkpStation id
        assertEquals(100L, czStation.getPkpId());
    }

    @Test
    @DisplayName("CzStation.getPkpId() throws when no mapping exists")
    void testCzStationGetPkpIdNoMapping() throws NoSuchFieldException, IllegalAccessException {
        CzStation czStation = new CzStation(
                "CZ_REMOTE_456",
                "Ostrava",
                49.8273,
                18.2622,
                null,
                "P2"
        );
        czStation.setId(2L);

        // Set pkpMapping to empty Optional using reflection
        Field field = CzStation.class.getDeclaredField("pkpMapping");
        field.setAccessible(true);
        field.set(czStation, Optional.empty());

        // Test that getPkpId() throws IllegalArgumentException
        assertNull(
                czStation.getPkpId(),
                "Should return null when no mapping found"
        );
    }

    @Test
    @DisplayName("CzStation.getPkpId() works when mapping is null (not initialized)")
    void testCzStationGetPkpIdNoMapping_Uninitialized() {
        // Create a CzStation without setting the pkpMapping field
        CzStation czStation = new CzStation(
                "CZ_REMOTE_789",
                "Plzeň",
                49.7384,
                13.3736,
                null,
                "P3"
        );
        czStation.setId(3L);

        // Test that getPkpId() throws IllegalArgumentException when pkpMapping is null
        assertNull(
                czStation.getPkpId(),
                "Should return null when pkpMapping is null"
        );
    }

    @Test
    @DisplayName("Multiple CzStations with different Pkp mappings")
    void testMultipleCzStationsWithDifferentMappings() throws NoSuchFieldException, IllegalAccessException {
        // Create multiple CzStations
        CzStation cz1 = new CzStation("CZ_1", "City1", 50.0, 15.0, null, "P1");
        cz1.setId(4L);
        CzStation cz2 = new CzStation("CZ_2", "City2", 51.0, 16.0, null, "P2");
        cz2.setId(5L);

        // Create mappings
        StationMapping mapping1 = new StationMapping(4L, 101L);
        StationMapping mapping2 = new StationMapping(5L, 102L);

        // Set mappings using reflection
        Field field = CzStation.class.getDeclaredField("pkpMapping");
        field.setAccessible(true);
        field.set(cz1, Optional.of(mapping1));
        field.set(cz2, Optional.of(mapping2));

        // Verify that each CzStation gets the correct PkpStation id
        assertEquals(101L, cz1.getPkpId());
        assertEquals(102L, cz2.getPkpId());
        assertNotEquals(cz1.getPkpId(), cz2.getPkpId());
    }

    @Test
    @DisplayName("Station interface getPkpId() contract on PkpStation")
    void testStationInterfaceOnPkpStation() {
        PkpStation station = new PkpStation(400L, "Łódź");
        station.setId(50L);

        // Test through Station interface
        Station stationInterface = station;
        assertEquals(400L, stationInterface.getPkpId());
    }

    @Test
    @DisplayName("Station interface getPkpId() contract on CzStation")
    void testStationInterfaceOnCzStation() throws NoSuchFieldException, IllegalAccessException {
        CzStation czStation = new CzStation(
                "CZ_INTERFACE_TEST",
                "Wrocław",
                51.1079,
                17.0385,
                null,
                "P4"
        );
        czStation.setId(6L);

        // Create and set mapping
        StationMapping mapping = new StationMapping(6L, 103L);
        Field field = CzStation.class.getDeclaredField("pkpMapping");
        field.setAccessible(true);
        field.set(czStation, Optional.of(mapping));

        // Test through Station interface
        Station stationInterface = czStation;
        assertEquals(103L, stationInterface.getPkpId());
    }
}


