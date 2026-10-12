package com.pdk.data.PKP;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pdk.data.PKP.dto.PkpCommercialCategoriesDto;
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
class PkpCommercialCategoryJsonTest {

    @Autowired
    private PkpCommercialCategoryRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String JSON = """
    {
      "generatedAt": "2026-04-21T10:53:32.8052762Z",
      "commercialCategories": [
        {
          "code": "IC",
          "name": "InterCity",
          "carrierCode": "IC",
          "speedCategoryCode": "DA"
        },
        {
          "code": "EIP",
          "name": "Express InterCity Premium",
          "carrierCode": "IC",
          "speedCategoryCode": "SZ"
        },
        {
          "code": "R",
          "name": "REGIO",
          "carrierCode": "PR",
          "speedCategoryCode": "LO"
        }
      ]
    }
    """;

    @Test
    void testJsonImport() throws Exception {

        PkpCommercialCategoriesDto dto =
                objectMapper.readValue(JSON, PkpCommercialCategoriesDto.class);

        assertEquals(3, dto.getCommercialCategories().size());

        dto.getCommercialCategories().forEach(c -> {
            PkpCommercialCategory entity = new PkpCommercialCategory(
                    c.getCode(),
                    c.getName(),
                    c.getCarrierCode(),
                    c.getSpeedCategoryCode()
            );
            repository.save(entity);
        });

        List<PkpCommercialCategory> all = repository.findAll();
        assertEquals(3, all.size());

        PkpCommercialCategory ic = repository.findByCodeAndCarrierCode("IC", "IC").orElseThrow();
        assertEquals("InterCity", ic.getName());

        PkpCommercialCategory eip = repository.findByCodeAndCarrierCode("EIP", "IC").orElseThrow();
        assertEquals("Express InterCity Premium", eip.getName());
    }
}