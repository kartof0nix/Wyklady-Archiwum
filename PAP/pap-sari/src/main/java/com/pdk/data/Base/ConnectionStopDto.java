package com.pdk.data.Base;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalTime;

@Data
@AllArgsConstructor
public class ConnectionStopDto {
    private Long stationId;
    private String stationName;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    private String platform;
    private String track;
}
