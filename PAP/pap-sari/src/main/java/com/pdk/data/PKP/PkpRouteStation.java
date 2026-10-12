package com.pdk.data.PKP;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

import com.pdk.data.Base.Stop;
import com.pdk.data.Base.Train;

@Entity
@Table(name = "pkp_route_station")
@Data
@NoArgsConstructor
public class PkpRouteStation implements Stop{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "station_id", nullable = false)
    private PkpStation station;

    @ManyToOne
    @JoinColumn(name = "route_id")
    private PkpRoute route;

    private Integer orderNumber;

    private String arrivalCommercialCategory;
    private String arrivalTrainNumber;

    private LocalTime arrivalTime;

    private String departureCommercialCategory;
    private String departureTrainNumber;
    private String departurePlatform;
    private String departureTrack;

    private LocalTime departureTime;

    @Override
    public long getLocalStationId() {
        return station.getLocalId();
    }

    @Override
    public long getRemoteStationId() {
        return station.getRemoteId();
    }

    @Override
    public String getPlatform() {
        return departurePlatform;
    }

    @Override
    public String getTrack() {
        return departureTrack;
    }

    @Override
    public long getTrainId() {
        return route.getLocalId();
    }

    @Override
    public Train getTrain() {
        return route;
    }
}