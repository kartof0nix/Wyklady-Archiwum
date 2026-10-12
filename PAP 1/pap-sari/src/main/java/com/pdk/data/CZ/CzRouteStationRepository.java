package com.pdk.data.CZ;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CzRouteStationRepository
        extends JpaRepository<CzRouteStation, Long> {
        List<CzRouteStation> findByStation_Id(Long stationId);
        
        // arrival-time based query for CZ routes
        List<CzRouteStation> findByStation_IdAndRoute_OperatingDatesAndArrivalTimeAfterOrderByArrivalTimeAsc(
            Long stationId,
            java.time.LocalDate date,
            java.time.LocalTime time,
            org.springframework.data.domain.Pageable pageable
        );
}