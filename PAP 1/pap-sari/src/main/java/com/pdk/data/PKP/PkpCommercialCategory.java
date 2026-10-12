package com.pdk.data.PKP;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pkp_commercial_category")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PkpCommercialCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    private String carrierCode;

    private String speedCategoryCode;

    public PkpCommercialCategory(String code, String name, String carrierCode, String speedCategoryCode) {
        this.code = code;
        this.name = name;
        this.carrierCode = carrierCode;
        this.speedCategoryCode = speedCategoryCode;
    }
}