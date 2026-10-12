package com.pdk.data.PKP.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class PkpRouteDto {

    private Long scheduleId;
    private Long orderId;
    private Long trainOrderId;

    private String carrierCode;
    private String nationalNumber;
    private String commercialCategorySymbol;

    private List<LocalDate> operatingDates;

    private List<PkpRouteStationDto> stations;
}