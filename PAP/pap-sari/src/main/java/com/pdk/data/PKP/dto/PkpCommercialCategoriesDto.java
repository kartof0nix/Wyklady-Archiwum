package com.pdk.data.PKP.dto;

import lombok.Data;

import java.util.List;

@Data
public class PkpCommercialCategoriesDto {

    private String generatedAt;
    private List<PkpCommercialCategoryDto> commercialCategories;
}