package com.pdk.data.Base;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the StationMapping entity and repository
 */
@SpringBootTest(classes = StationMappingTestApplication.class)
@ActiveProfiles("test")
@Transactional
class StationMappingRepositoryTest {

    @Autowired
    private StationMappingRepository repository;

    @Test
    @DisplayName("Save and retrieve station mapping by CzStation ID")
    void testSaveAndRetrieveByCzId() {
        StationMapping mapping = new StationMapping(1L, 10L);
        repository.save(mapping);

        var result = repository.findByCzStationId(1L);
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getCzStationId());
        assertEquals(10L, result.get().getPkpStationId());
    }

    @Test
    @DisplayName("Save and retrieve station mapping by PkpStation ID")
    void testSaveAndRetrieveByPkpId() {
        StationMapping mapping = new StationMapping(2L, 20L);
        repository.save(mapping);

        var result = repository.findByPkpStationId(20L);
        assertTrue(result.isPresent());
        assertEquals(2L, result.get().getCzStationId());
        assertEquals(20L, result.get().getPkpStationId());
    }

    @Test
    @DisplayName("Check existence by CzStation ID")
    void testExistsByCzId() {
        StationMapping mapping = new StationMapping(3L, 30L);
        repository.save(mapping);

        assertTrue(repository.existsByCzStationId(3L));
        assertFalse(repository.existsByCzStationId(999L));
    }

    @Test
    @DisplayName("Check existence by PkpStation ID")
    void testExistsByPkpId() {
        StationMapping mapping = new StationMapping(4L, 40L);
        repository.save(mapping);

        assertTrue(repository.existsByPkpStationId(40L));
        assertFalse(repository.existsByPkpStationId(999L));
    }

    @Test
    @DisplayName("Save multiple mappings and retrieve different ones")
    void testMultipleMappings() {
        StationMapping mapping1 = new StationMapping(5L, 50L);
        StationMapping mapping2 = new StationMapping(6L, 60L);
        StationMapping mapping3 = new StationMapping(7L, 70L);

        repository.save(mapping1);
        repository.save(mapping2);
        repository.save(mapping3);

        assertEquals(50L, repository.findByCzStationId(5L).orElseThrow().getPkpStationId());
        assertEquals(60L, repository.findByCzStationId(6L).orElseThrow().getPkpStationId());
        assertEquals(70L, repository.findByCzStationId(7L).orElseThrow().getPkpStationId());
    }

    @Test
    @DisplayName("Return empty Optional when mapping not found by CzStation ID")
    void testNotFoundByCzId() {
        var result = repository.findByCzStationId(999L);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Return empty Optional when mapping not found by PkpStation ID")
    void testNotFoundByPkpId() {
        var result = repository.findByPkpStationId(999L);
        assertTrue(result.isEmpty());
    }
}
