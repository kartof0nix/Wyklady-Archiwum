package com.pdk.data.Base;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data
@AllArgsConstructor
public class ConnectionResultDto {
    private Long routeId;
    // private String trainNumber;          // np. numer pociągu ze stacji początkowej
    // private String carrierCode;          // np. PKPIC, PR
    // private String commercialCategory;   // np. IC, TLK, REGIO

    private Long startStationId;
    private LocalTime departureTime;
    private String departurePlatform;
    private String departureTrack;

    private Long endStationId;
    private LocalTime arrivalTime;

    private List<ConnectionStopDto> stops;
}