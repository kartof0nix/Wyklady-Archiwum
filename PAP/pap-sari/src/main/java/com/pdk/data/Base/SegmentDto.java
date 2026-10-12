package com.pdk.data.Base;

import java.time.LocalTime;

public class SegmentDto {

    private Long trainId;
    private String fromStation;
    private String toStation;
    private LocalTime departureTime;
    private LocalTime arrivalTime;

    private String platform;
    private String track;

    public SegmentDto() {}

    public SegmentDto(Long trainId,
                      String fromStation,
                      String toStation,
                      LocalTime departureTime,
                      LocalTime arrivalTime,
                      String platform,
                      String track) {
        this.trainId = trainId;
        this.fromStation = fromStation;
        this.toStation = toStation;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.platform = platform;
        this.track = track;
    }

    public Long getTrainId() { return trainId; }
    public String getFromStation() { return fromStation; }
    public String getToStation() { return toStation; }
    public LocalTime getDepartureTime() { return departureTime; }
    public LocalTime getArrivalTime() { return arrivalTime; }

    public String getPlatform() { return platform; }
    public String getTrack() { return track; }

    public void setTrainId(Long trainId) { this.trainId = trainId; }
    public void setFromStation(String fromStation) { this.fromStation = fromStation; }
    public void setToStation(String toStation) { this.toStation = toStation; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }
    public void setArrivalTime(LocalTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public void setPlatform(String platform) { this.platform = platform; }
    public void setTrack(String track) { this.track = track; }
}