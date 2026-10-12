package com.pdk.data.PKP;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.pdk.data.Base.Stop;
import com.pdk.data.Base.Train;

@Entity
@Table(name = "pkp_route")
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PkpRoute implements Train{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne
    @JoinColumn(name = "schedule_id")
    private PkpSchedule schedule;

    @Column(name = "schedule_id", insertable = false, updatable = false)
    private Long scheduleId;

    private Long orderId;
    private Long trainOrderId;

    private String carrierCode;
    private String nationalNumber;
    private String commercialCategorySymbol;


    @ElementCollection
    @CollectionTable(
            name = "pkp_route_operating_dates",
            joinColumns = @JoinColumn(name = "route_id")
    )
    @Column(name = "operating_date")
    @Temporal(TemporalType.DATE)
    private List<LocalDate> operatingDates = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "route_id")
    private List<PkpRouteStation> stations = new ArrayList<>();

    public void addStation(PkpRouteStation station) {
        stations.add(station);
        station.setRoute(this);
    }

    @Override
    public long getLocalId() {
        return (id == null ? 0L : id.longValue()) + Train.PKP_ID_OFFSET;
    }

    @Override
    public List<Stop> getRoute() {
        ArrayList<Stop> res = new ArrayList<Stop>();
        for(Stop i : stations){
            res.add(i);
        } return res;
    }

    @Override
    public String getName() {
        return nationalNumber;
    }

    @Override
    public String getCode() {
        return nationalNumber;
    }

    @Override
    public String getFullName() {
        return carrierCode + commercialCategorySymbol + nationalNumber;
    }

    @Override
    public Boolean isOnDate(LocalDate date) {
        return operatingDates.contains(date);
    }
}