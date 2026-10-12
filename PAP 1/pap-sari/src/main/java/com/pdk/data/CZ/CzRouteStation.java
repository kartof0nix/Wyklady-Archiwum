package com.pdk.data.CZ;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.pdk.data.Base.Stop;
import com.pdk.data.Base.Train;

import java.time.LocalTime;

@Entity
@Table(name = "cz_route_station")
@Data
@NoArgsConstructor
public class CzRouteStation implements Stop  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(
            name = "station_id",
            nullable = false
    )
    private CzStation station;

    @ManyToOne
    @JoinColumn(name = "route_id")
    private CzRoute route;

    private Integer orderNumber;

    private LocalTime arrivalTime;

    private LocalTime departureTime;

    private String platform;

    private String pickupType;

    private String dropOffType;

    @Override
    public long getTrainId() {
        return route.getLocalId();
    }

    @Override
    public long getLocalStationId() {
        return station.getLocalId();
    }

    @Override
    public long getRemoteStationId() {
        return station.getLocalId();
    }

    @Override
    public String getTrack() {
        return "";
    }

    @Override
    public Train getTrain() {
        return route;
    }
}