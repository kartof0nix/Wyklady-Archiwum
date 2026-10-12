package com.pdk.data.api.pkp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pdk.data.PKP.dto.PkpScheduleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class PkpApiSchedule {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public PkpScheduleDto getSchedule() {

        LocalDate dateFrom = LocalDate.now();
        LocalDate dateTo = LocalDate.now().plusDays(3);

        String json = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/schedules")
                        .queryParam("dateFrom", dateFrom)
                        .queryParam("dateTo", dateTo)
                        .build())
                .retrieve()
                .body(String.class);

        try {

            return objectMapper.readValue(
                    json,
                    PkpScheduleDto.class
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Cannot parse schedule JSON",
                    e
            );
        }
    }
}