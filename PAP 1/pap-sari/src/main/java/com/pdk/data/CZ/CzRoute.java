package com.pdk.data.CZ;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.pdk.data.Base.Stop;
import com.pdk.data.Base.Train;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cz_route")
@Data
@NoArgsConstructor
public class CzRoute implements Train {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String agencyId;

    private String routeId;

    private String routeShortName;

    private String routeLongName;

    private String routeType;

    @Column(unique = true)
    private String tripId;

    private String serviceId;

    @ManyToOne
    @JoinColumn(name = "schedule_id")
    private CzSchedule schedule;

    @ManyToOne
    @JoinColumn(name = "calendar_id")
    private CzCalendar calendar;

    
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "route_id")
    private List<CzRouteStation> stations = new ArrayList<>();

    @Override
    public long getLocalId() {
        return (id == null ? 0L : id.longValue()) + Train.CZ_ID_OFFSET;
    }

    @Override
    public List<Stop> getRoute() {
        return getStations().stream().map((CzRouteStation s) -> (Stop) s ).toList();
    }

    @Override
    public List<LocalDate> getOperatingDates() {
        LocalDate start = calendar.getStartDate();
        LocalDate end = calendar.getEndDate();
        ArrayList<LocalDate> res = new ArrayList<>();
        end = end.plusDays(1);
        while(! start.equals(end)){
            if(isOnDate(start)) res.add(start);
            start = start.plusDays(1);
        }
        return res;
    }

    @Override
    public String getName() {
        return routeLongName;
    }

    @Override
    public String getCode() {
        return routeShortName;
    }

    @Override
    public String getFullName() {
        return routeLongName;
    }
    @Override
    public Boolean isOnDate(LocalDate date) {
        if (calendar == null
                || date == null
                || calendar.getStartDate() == null
                || calendar.getEndDate() == null) {
            return false;
        }
        if (date.isBefore(calendar.getStartDate())
                || date.isAfter(calendar.getEndDate())) {
            return false;
        }
        return switch (date.getDayOfWeek()) {
            case MONDAY -> Boolean.TRUE.equals(calendar.getMonday());
            case TUESDAY -> Boolean.TRUE.equals(calendar.getTuesday());
            case WEDNESDAY -> Boolean.TRUE.equals(calendar.getWednesday());
            case THURSDAY -> Boolean.TRUE.equals(calendar.getThursday());
            case FRIDAY -> Boolean.TRUE.equals(calendar.getFriday());
            case SATURDAY -> Boolean.TRUE.equals(calendar.getSaturday());
            case SUNDAY -> Boolean.TRUE.equals(calendar.getSunday());
        };
    }
}