package com.pdk.data.PKP;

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
class PkpCarrierRepositoryTest {

    @Autowired
    private PkpCarrierRepository repository;

    @Test
    void testCrud() {

        PkpCarrier c1 = new PkpCarrier();
        c1.setCode("IC");
        c1.setName("Intercity");

        PkpCarrier c2 = new PkpCarrier();
        c2.setCode("PR");
        c2.setName("Polregio");

        repository.save(c1);
        repository.save(c2);

        PkpCarrier ic = repository.findByCode("IC").orElseThrow();
        assertEquals("Intercity", ic.getName());

        ic.setName("PKP Intercity");
        repository.save(ic);

        PkpCarrier updated = repository.findByCode("IC").orElseThrow();
        assertEquals("PKP Intercity", updated.getName());

        List<PkpCarrier> all = repository.findAll();
        assertEquals(2, all.size());

        repository.delete(updated);

        assertTrue(repository.findByCode("IC").isEmpty());
    }
}