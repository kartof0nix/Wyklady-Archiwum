package com.pdk.data.PKP.dto;

import lombok.Data;

@Data
public class PkpRouteStationDto {

    private Long stationId;
    private Integer orderNumber;

    private String arrivalCommercialCategory;
    private String arrivalTrainNumber;
    private String arrivalTime;

    private String departureCommercialCategory;
    private String departureTrainNumber;
    private String departurePlatform;
    private String departureTrack;
    private String departureTime;
}