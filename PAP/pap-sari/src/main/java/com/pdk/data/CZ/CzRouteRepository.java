package com.pdk.data.CZ;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalTime;
import java.util.List;

public interface CzRouteRepository
        extends JpaRepository<CzRoute, Long> {

    boolean existsByRouteId(
            String routeId
    );

    @Query("""
            select r.routeId
            from CzRoute r
            where r.routeId is not null
            """)
    List<String> findAllRouteIds();

        @Query("""
            SELECT sStart.route
            FROM CzRouteStation sStart
            JOIN CzRouteStation sEnd ON sStart.route.id = sEnd.route.id
            WHERE sStart.station.id = :startStationId
              AND sEnd.station.id = :endStationId
              AND sStart.orderNumber < sEnd.orderNumber
              AND sStart.departureTime >= :searchTime
            ORDER BY sStart.departureTime ASC
            """)
    List<CzRoute> findConnections(
            @Param("startStationId") Long startStationId,
            @Param("endStationId") Long endStationId,
            @Param("searchTime") LocalTime searchTime
    );

        @Query("SELECT COUNT(r) > 0 FROM CzRoute r " +
           "JOIN r.stations sStart " +
           "JOIN r.stations sEnd " +
           "WHERE sStart.station.id = :startStationId " +
           "AND sEnd.station.id = :endStationId " +
           "AND sStart.orderNumber < sEnd.orderNumber")
    boolean existsConnection(@Param("startStationId") Long startStationId,
                             @Param("endStationId") Long endStationId);
        @Query("""
        SELECT COUNT(r) > 0
        FROM CzRoute r
        JOIN r.stations sStart
        JOIN r.stations sEnd
        WHERE sStart.station.name = :startStation
          AND sEnd.station.name = :endStation
          AND sStart.orderNumber < sEnd.orderNumber
        """)
    boolean existsByStationNames(
            @Param("startStation") String startStation,
            @Param("endStation") String endStation
    );

}