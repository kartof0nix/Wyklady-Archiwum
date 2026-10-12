package com.pdk.data.PKP;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = PkpTestApplication.class)
@ActiveProfiles("test")
@Transactional
class PkpStationRepositoryTest {

    @Autowired
    private PkpStationRepository repository;

    @Test
    @DisplayName("CRUD PKP Station")
    void testStationCrud() {

        PkpStation s14 = new PkpStation(14L, "Gdańsk");
        PkpStation s15 = new PkpStation(15L, "Lublin");

        repository.save(s14);
        repository.save(s15);

        PkpStation a15 = repository.findByRemoteId(15L)
                .orElse(null);

        assertNotNull(a15);
        assertEquals("Lublin", a15.getName());
        assertEquals(15L, a15.getRemoteId());

        PkpStation a14 = repository.findByRemoteId(14L)
                .orElse(null);

        assertNotNull(a14);
        assertEquals("Gdańsk", a14.getName());
        assertEquals(14L, a14.getRemoteId());

        a15.setName("Warszawa");
        repository.save(a15);

        PkpStation b15 = repository.findByRemoteId(15L)
                .orElse(null);

        assertNotNull(b15);
        assertEquals("Warszawa", b15.getName());

        List<PkpStation> all = repository.findAll();

        assertTrue(all.stream().anyMatch(s -> s.getRemoteId() != null && s.getRemoteId().equals(14L)));
        assertTrue(all.stream().anyMatch(s -> s.getRemoteId() != null && s.getRemoteId().equals(15L)));

        repository.delete(b15);

        List<PkpStation> afterDelete = repository.findAll();

        assertTrue(afterDelete.stream().anyMatch(s -> s.getRemoteId() != null && s.getRemoteId().equals(14L)));
        assertFalse(afterDelete.stream().anyMatch(s -> s.getRemoteId() != null && s.getRemoteId().equals(15L)));
    }
}