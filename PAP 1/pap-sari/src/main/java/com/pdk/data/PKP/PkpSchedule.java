package com.pdk.data.PKP;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pkp_schedule")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PkpSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    private ZonedDateTime generatedAt;

    private ZonedDateTime periodFrom;

    private ZonedDateTime periodTo;

    @OneToMany(
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JoinColumn(name = "schedule_id")
    @ToString.Exclude //wątpliwa użyteczność
    private List<PkpRoute> routes = new ArrayList<>();

    public void addRoute(PkpRoute route) {
        if (this.routes == null) {
            this.routes = new java.util.ArrayList<>();
        }
        this.routes.add(route);
        route.setSchedule(this);
    }
}