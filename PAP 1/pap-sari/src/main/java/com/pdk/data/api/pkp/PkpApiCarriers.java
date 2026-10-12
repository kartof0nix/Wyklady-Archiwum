package com.pdk.data.api.pkp;

import com.pdk.data.PKP.dto.PkpCarriersDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class PkpApiCarriers {

    private final RestClient restClient;

    public PkpCarriersDto getCarriers() {

        return restClient.get()
                .uri("/api/v1/dictionaries/carriers")
                .retrieve()
                .body(PkpCarriersDto.class);
    }
}