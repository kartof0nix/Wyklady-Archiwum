package com.pdk.data.PKP.dto;

import lombok.Data;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@Data
public class PkpScheduleDto {

    private ZonedDateTime generatedAt;
    private PeriodDto period;

    private List<PkpRouteDto> routes;

    /*
     * TO JEST WAŻNE
     */

    private DictionariesDto dictionaries;

    @Data
    public static class PeriodDto {

        private String from;
        private String to;
    }

    @Data
    public static class DictionariesDto {

        private Map<String, PkpStationsDto.StationDto> stations;

        private Map<String, String> carriers;

        private Map<String, String> commercialCategories;

        //private Map<String, String> stopTypes;

        //private Map<String, String> connectionTypes;
    }
}