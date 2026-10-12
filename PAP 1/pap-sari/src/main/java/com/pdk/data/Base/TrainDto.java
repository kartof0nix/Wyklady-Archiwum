package com.pdk.data.Base;

import java.util.List;
import lombok.Data;

@Data
public class TrainDto {

    private long localId;
    private List<StopDto> route;
    private String name;
    private String code;
    private String fullName;
}
