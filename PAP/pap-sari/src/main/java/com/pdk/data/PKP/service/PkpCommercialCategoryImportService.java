package com.pdk.data.PKP.service;

import com.pdk.data.PKP.*;
import com.pdk.data.PKP.dto.*;
import com.pdk.data.api.pkp.PkpApiCommercialCategories;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PkpCommercialCategoryImportService {

    private final PkpApiCommercialCategories api;
    private final PkpCommercialCategoryRepository repository;

    @Transactional
    public void importCommercialCategories() {

        PkpCommercialCategoriesDto dto = api.getCommercialCategories();

        Map<String, PkpCommercialCategory> cache = new HashMap<>();

        dto.getCommercialCategories().forEach(catDto -> {

            String key = catDto.getCode() + "|" + catDto.getCarrierCode();

            PkpCommercialCategory entity = cache.computeIfAbsent(key, k ->
                    new PkpCommercialCategory(
                            catDto.getCode(),
                            catDto.getName(),
                            catDto.getCarrierCode(),
                            catDto.getSpeedCategoryCode()
                    )
            );

            repository.save(entity);
        });
    }
}