package com.pdk.data.Base;

import java.time.LocalDate;
import java.time.LocalTime;

public interface Stop {

    long PKP_ID_OFFSET = Station.PKP_ID_OFFSET;
    long CZ_ID_OFFSET = Station.CZ_ID_OFFSET;
    long getTrainId();
    Train getTrain();
    long getLocalStationId();
    long getRemoteStationId();
    LocalTime getArrivalTime();
    LocalTime getDepartureTime();
    String getPlatform();
    String getTrack();
    Station getStation();
    
    default StopDto toDto() {
        StopDto dto = new StopDto();
        dto.setTrainId(getTrainId());
        dto.setLocalStationId(getLocalStationId());
        dto.setRemoteStationId(getRemoteStationId());
        dto.setArrivalTime(getArrivalTime());
        dto.setDepartureTime(getDepartureTime());
        dto.setPlatform(getPlatform());
        dto.setTrack(getTrack());
        dto.setStation(getStation().toDto());
        return dto;
    }
    default Boolean isStopOnDate(LocalDate date) {

        Train train = getTrain();

        if (train == null || train.getRoute().isEmpty()) {
            return false;
        }

        Stop firstStop = train.getRoute().get(0);

        LocalTime firstTime =
                firstStop.getArrivalTime() != null
                        ? firstStop.getArrivalTime()
                        : firstStop.getDepartureTime();

        LocalTime currentTime =
                getArrivalTime() != null
                        ? getArrivalTime()
                        : getDepartureTime();

        if (firstTime == null || currentTime == null) {
            return false;
        }

        if (currentTime.isBefore(firstTime)) {
            date = date.minusDays(1);
        }

        return train.isOnDate(date);
    }
}
