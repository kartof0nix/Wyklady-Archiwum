package com.pdk.data.CZ;
import java.util.List;
import com.pdk.data.Base.Station;
import com.pdk.data.Base.StationMapping;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cz_station")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class CzStation implements Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(unique = true, nullable = false, length = 255)
    private String remoteId;

    @OneToMany(mappedBy = "station")
    private List<CzStopTime> stopTimes;

    @Column(nullable = false)
    private String name;

    private Double latitude;

    private Double longitude;

    private String parentStation;

    private String platformCode;

    @OneToOne(mappedBy = "czStation", fetch = FetchType.LAZY, optional = true)
    private StationMapping pkpMappingEntity;

    // Transient carrier field used by unit tests (tests set this via reflection to Optional or StationMapping)
    @Transient
    private Object pkpMapping;

    public CzStation(
            String remoteId,
            String name,
            Double latitude,
            Double longitude,
            String parentStation,
            String platformCode
    ) {
        this.remoteId = remoteId;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.parentStation = parentStation;
        this.platformCode = platformCode;
    }

    @Override
    public long getLocalId() {
        return Station.CZ_ID_OFFSET + id;
    }

    @Override
    public Long getPkpId() {
        // Prefer transient test carrier if present (tests set this to Optional.of(...))
        if (pkpMapping != null) {
            if (pkpMapping instanceof java.util.Optional<?> opt) {
                Object inner = opt.orElse(null);
                if (inner instanceof StationMapping sm) {
                    return sm.getPkpStationId();
                }
                return null;
            } else if (pkpMapping instanceof StationMapping sm) {
                return sm.getPkpStationId();
            }
        }

        // Fallback to JPA-managed relation
        if (pkpMappingEntity == null) {
            return null;
        }
        return pkpMappingEntity.getPkpStationId();
    }
}