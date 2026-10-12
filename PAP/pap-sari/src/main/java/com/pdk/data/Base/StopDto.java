package com.pdk.data.Base;

import java.time.LocalTime;
import lombok.Data;

@Data
public class StopDto {
    private StationDto station;
    private long trainId;
    private long localStationId;
    private long remoteStationId;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    private String platform;
    private String track;
}
