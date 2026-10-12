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
class PkpCommercialCategoryRepositoryTest {

    @Autowired
    private PkpCommercialCategoryRepository repository;

    @Test
    @DisplayName("CommercialCategory CRUD test")
    void testCrud() {
        PkpCommercialCategory c1 = new PkpCommercialCategory();
        c1.setCode("IC");
        c1.setName("InterCity");
        c1.setCarrierCode("IC");
        c1.setSpeedCategoryCode("DA");

        PkpCommercialCategory c2 = new PkpCommercialCategory();
        c2.setCode("EIP");
        c2.setName("Express InterCity Premium");
        c2.setCarrierCode("IC");
        c2.setSpeedCategoryCode("SZ");

        repository.save(c1);
        repository.save(c2);

        PkpCommercialCategory ic = repository.findByCodeAndCarrierCode("IC", "IC")
                .orElseThrow();

        assertEquals("InterCity", ic.getName());
        assertEquals("DA", ic.getSpeedCategoryCode());

        PkpCommercialCategory eip = repository.findByCodeAndCarrierCode("EIP", "IC")
                .orElseThrow();

        assertEquals("Express InterCity Premium", eip.getName());

        ic.setName("PKP InterCity");
        repository.save(ic);

        PkpCommercialCategory updated = repository.findByCodeAndCarrierCode("IC", "IC")
                .orElseThrow();

        assertEquals("PKP InterCity", updated.getName());

        List<PkpCommercialCategory> all = repository.findAll();
        assertEquals(2, all.size());

        assertTrue(all.stream().anyMatch(c ->
                c.getCode().equals("IC") && c.getCarrierCode().equals("IC")));

        assertTrue(all.stream().anyMatch(c ->
                c.getCode().equals("EIP") && c.getCarrierCode().equals("IC")));

        repository.delete(updated);

        assertTrue(repository.findByCodeAndCarrierCode("IC", "IC").isEmpty());
        assertEquals(1, repository.findAll().size());
    }
}