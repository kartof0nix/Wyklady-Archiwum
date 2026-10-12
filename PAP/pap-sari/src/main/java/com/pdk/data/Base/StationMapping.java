package com.pdk.data.Base;

import com.pdk.data.CZ.CzStation;
import jakarta.persistence.*;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.ConstraintMode;
import lombok.*;

/**
 * Maps CzStation IDs to PkpStation IDs to resolve duplicates between the two providers
 */
@Entity
@Table(name = "station_mapping", uniqueConstraints = {
    @UniqueConstraint(columnNames = "cz_station_id"),
    @UniqueConstraint(columnNames = "pkp_station_id")
})
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StationMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, name = "cz_station_id")
    private Long czStationId;

    @Column(nullable = false, name = "pkp_station_id")
    private Long pkpStationId;

        @OneToOne
        @JoinColumn(name = "cz_station_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
        private CzStation czStation;

    public StationMapping(Long czStationId, Long pkpStationId) {
        this.czStationId = czStationId;
        this.pkpStationId = pkpStationId;
    }
}

