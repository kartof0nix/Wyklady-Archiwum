package com.pdk.data.PKP.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FavoriteDTO {
    private Long fid;
    private Long fromStationId;
    private String fromStationName;
    private Long toStationId;
    private String toStationName;
}