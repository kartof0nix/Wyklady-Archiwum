package com.pdk.data.api.pkp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient(@Value("${pkp.api.key}") String apiKey) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("pkp.api.key is missing!");
        }

        return RestClient.builder()
                .baseUrl("https://pdp-api.plk-sa.pl")
                .defaultHeader("X-API-Key", apiKey)
                .build();
    }
}