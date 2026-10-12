package com.pdk.data.PKP;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pdk.data.PKP.dto.PkpCarriersDto;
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
class PkpCarrierJsonTest {

    @Autowired
    private PkpCarrierRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String JSON = """
    {
      "generatedAt": "2026-04-21T10:49:52.6597397Z",
      "carriers": [
        {
          "code": "IC",
          "name": "PKP Intercity",
          "validFrom": "1999-01-01T00:00:00",
          "validTo": "2999-12-31T00:00:00"
        },
        {
          "code": "PR",
          "name": "POLREGIO S.A.",
          "validFrom": "1999-01-01T00:00:00",
          "validTo": "2999-12-31T00:00:00"
        },
        {
          "code": "KM",
          "name": "Koleje Mazowieckie",
          "validFrom": "1999-01-01T00:00:00",
          "validTo": "2999-12-31T00:00:00"
        }
      ]
    }
    """;

    @Test
    void testCarrierImport() throws Exception {

        PkpCarriersDto dto =
                objectMapper.readValue(JSON, PkpCarriersDto.class);

        assertNotNull(dto);
        assertEquals(3, dto.getCarriers().size());

        dto.getCarriers().forEach(c -> {

            PkpCarrier entity = new PkpCarrier();
            entity.setCode(c.getCode());
            entity.setName(c.getName());
            entity.setValidFrom(c.getValidFrom());
            entity.setValidTo(c.getValidTo());

            repository.save(entity);
        });

        List<PkpCarrier> all = repository.findAll();
        assertEquals(3, all.size());

        PkpCarrier ic = repository.findByCode("IC").orElseThrow();
        assertEquals("PKP Intercity", ic.getName());

        PkpCarrier pr = repository.findByCode("PR").orElseThrow();
        assertEquals("POLREGIO S.A.", pr.getName());

        PkpCarrier km = repository.findByCode("KM").orElseThrow();
        assertEquals("Koleje Mazowieckie", km.getName());
    }
}