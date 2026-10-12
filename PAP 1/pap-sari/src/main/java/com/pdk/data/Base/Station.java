package com.pdk.data.Base;
public interface Station {

    long PKP_ID_OFFSET = 0 * 1000L*1000*1000*1000;
    long CZ_ID_OFFSET = 1 * 1000L*1000*1000*1000;
    String getName();
    long getLocalId();
    Long getPkpId();
    default StationDto toDto() {
        StationDto dto = new StationDto();
        dto.setLocalId(getLocalId());
        dto.setName(getName());
        dto.setPkpId(getPkpId() != null ? getPkpId() : -1L);
        return dto;
    }
}
