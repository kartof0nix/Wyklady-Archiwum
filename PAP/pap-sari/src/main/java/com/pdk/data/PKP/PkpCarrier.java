package com.pdk.data.PKP;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pkp_carrier")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PkpCarrier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    private String name;

    private LocalDateTime validFrom;

    private LocalDateTime validTo;

    public PkpCarrier(String code, String name) {
        this.code = code;
        this.name = name;
    }
}