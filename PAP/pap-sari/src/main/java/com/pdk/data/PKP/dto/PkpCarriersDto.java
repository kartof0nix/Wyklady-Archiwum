package com.pdk.data.PKP.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PkpCarriersDto {

    private String generatedAt;
    private List<CarrierDto> carriers;

    @Data
    public static class CarrierDto {
        private String code;
        private String name;
        private LocalDateTime validFrom;
        private LocalDateTime validTo;
    }
}