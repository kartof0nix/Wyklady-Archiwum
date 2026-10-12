package com.pdk.data.PKP;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface PkpRouteStationRepository extends JpaRepository<PkpRouteStation, Long> {

    List<PkpRouteStation> findByStation_Id(Long stationId);
    List<PkpRouteStation> findByStation_IdAndDepartureTimeAfter(
        Long stationId,
        LocalTime time,
        Pageable pageable
    );
    List<PkpRouteStation> findByStation_IdAndRoute_OperatingDatesAndDepartureTimeAfterOrderByDepartureTimeAsc(
        Long stationId,
        LocalDate date,
        LocalTime time,
        Pageable pageable
    );

    // arrival-time based query to support searching arrivals ordering by arrival time
    List<PkpRouteStation> findByStation_IdAndRoute_OperatingDatesAndArrivalTimeAfterOrderByArrivalTimeAsc(
        Long stationId,
        LocalDate date,
        LocalTime time,
        Pageable pageable
    );
}
