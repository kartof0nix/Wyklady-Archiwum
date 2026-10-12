package com.pdk.data.PKP.service;

import com.pdk.data.PKP.PkpCarrier;
import com.pdk.data.PKP.PkpCarrierRepository;
import com.pdk.data.PKP.dto.PkpCarriersDto;
import com.pdk.data.api.pkp.PkpApiCarriers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PkpCarrierImportService {

    private final PkpApiCarriers pkpApi;
    private final PkpCarrierRepository repository;

    @Transactional
    public void importCarriers() {

        PkpCarriersDto dto = pkpApi.getCarriers();

        if (dto == null || dto.getCarriers() == null) return;

        Map<String, PkpCarrier> cache = new HashMap<>();

        repository.findAll().forEach(c -> cache.put(c.getCode(), c));

        dto.getCarriers().forEach(c -> {

            if (c == null || c.getCode() == null) return;

            PkpCarrier entity = cache.get(c.getCode());

            if (entity == null) {
                entity = new PkpCarrier();
                entity.setCode(c.getCode());
                cache.put(c.getCode(), entity);
            }

            entity.setName(c.getName());
            entity.setValidFrom(c.getValidFrom());
            entity.setValidTo(c.getValidTo());
        });

        repository.saveAll(cache.values());
    }
}