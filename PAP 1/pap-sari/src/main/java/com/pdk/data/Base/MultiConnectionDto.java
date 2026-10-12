package com.pdk.data.Base;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalTime;
import java.util.List;

@Data
@AllArgsConstructor
public class MultiConnectionDto {
    private List<SegmentDto> segments;
    private List<Long> routeIds;
    private Long startStationId;
    private LocalTime departureTime;
    private String departurePlatform;
    private String departureTrack;

    private Long endStationId;
    private LocalTime arrivalTime;
    private String arrivalPlatform;
    private String arrivalTrack;

    private List<ConnectionStopDto> stops;
}
