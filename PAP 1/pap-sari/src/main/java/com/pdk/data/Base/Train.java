package com.pdk.data.Base;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public interface Train {

    long PKP_ID_OFFSET = Station.PKP_ID_OFFSET;
    long CZ_ID_OFFSET = Station.CZ_ID_OFFSET;

    long getLocalId();
    List<Stop> getRoute();
    List<LocalDate> getOperatingDates();
    Boolean isOnDate(LocalDate date);
    
    String getName();
    String getCode();
    String getFullName();

    default TrainDto toDto() {
        TrainDto dto = new TrainDto();
        dto.setLocalId(getLocalId());
        dto.setName(getName());
        dto.setCode(getCode());
        dto.setFullName(getFullName());

        List<StopDto> routeDto = new ArrayList<>();
        if (getRoute() != null) {
            for (Stop stop : getRoute()) {
                if (stop != null) {
                    routeDto.add(stop.toDto());
                }
            }
        }
        dto.setRoute(routeDto);
        return dto;
    }

}
