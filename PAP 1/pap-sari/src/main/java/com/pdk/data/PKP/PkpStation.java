package com.pdk.data.PKP;

import com.pdk.data.Base.Station;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pkp_station")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class PkpStation implements Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(unique = true, nullable = false)
    private Long remoteId;

    private String name;

    public PkpStation(Long remoteId, String name) {
        this.remoteId = remoteId;
        this.name = name;
    }

    @Override
    public long getLocalId() {
        return Station.PKP_ID_OFFSET + (id != null ? id : 0L);
    }

    @Override
    public Long getPkpId() {
        return remoteId;
    }
}