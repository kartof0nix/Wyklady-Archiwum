package com.pdk.data.CZ;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cz_schedule")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true) 
public class CzSchedule {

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
    @ToString.Exclude
    private List<CzRoute> routes = new ArrayList<>();

    public void addRoute(CzRoute route) {

        if (this.routes == null) {
            this.routes = new ArrayList<>();
        }

        this.routes.add(route);

        route.setSchedule(this);
    }
}