package com.pdk.data.api.pkp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pdk.data.PKP.dto.PkpCommercialCategoriesDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class PkpApiCommercialCategories {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public PkpCommercialCategoriesDto getCommercialCategories() {

        String json = restClient.get()
                .uri("/api/v1/dictionaries/commercial-categories")
                .retrieve()
                .body(String.class);

        try {
            return objectMapper.readValue(json, PkpCommercialCategoriesDto.class);
        } catch (Exception e) {
            throw new RuntimeException("Cannot parse commercial categories JSON", e);
        }
    }
}