package com.pdk.data.PKP;

import java.util.List;
import java.util.Optional;
import java.time.LocalTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PkpRouteRepository extends JpaRepository<PkpRoute, Long> {
@Query("SELECT r FROM PkpRoute r " +
           "JOIN r.stations sStart " +
           "JOIN r.stations sEnd " +
           "WHERE sStart.station.id = :startStationId " +
           "AND sEnd.station.id = :endStationId " +
           "AND sStart.orderNumber < sEnd.orderNumber " +
           "AND sStart.departureTime >= :searchTime " +
           "ORDER BY sStart.departureTime ASC")

    List<PkpRoute> findConnections(
            @Param("startStationId") Long startStationId,
            @Param("endStationId") Long endStationId,
            @Param("searchTime") LocalTime searchTime
    );

    @Query("SELECT r FROM PkpRoute r " +
           "JOIN r.stations sStart " +
           "JOIN r.stations sEnd " +
           "WHERE sStart.station.name = :startStationName " +
           "AND sEnd.station.name = :endStationName " +
           "AND sStart.orderNumber < sEnd.orderNumber " +
           "AND sStart.departureTime >= :searchTime " +
           "ORDER BY sStart.departureTime ASC")

    List<PkpRoute> findConnectionsByName(
            @Param("startStationName") String startStationName,
            @Param("endStationName") String endStationName,
            @Param("searchTime") LocalTime searchTime
    );

    @Query("SELECT COUNT(r) > 0 FROM PkpRoute r " +
           "JOIN r.stations sStart " +
           "JOIN r.stations sEnd " +
           "WHERE sStart.station.id = :startStationId " +
           "AND sEnd.station.id = :endStationId " +
           "AND sStart.orderNumber < sEnd.orderNumber")
    boolean existsConnection(@Param("startStationId") Long startStationId,
                             @Param("endStationId") Long endStationId);

    @Query("SELECT COUNT(r) > 0 FROM PkpRoute r " +
           "JOIN r.stations sStart " +
           "JOIN r.stations sEnd " +
           "WHERE sStart.station.name = :startStation " +
           "AND sEnd.station.name = :endStation " +
           "AND sStart.orderNumber < sEnd.orderNumber")
    boolean existsByStationNames(
            @Param("startStation") String startStation,
            @Param("endStation") String endStation
    );

    List<PkpRoute> findByNationalNumber(String string);

    // helpers for import: find or delete by orderId
    java.util.Optional<PkpRoute> findByOrderId(Long orderId);
    void deleteByOrderId(Long orderId);
}