package com.pdk.data.Base;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StationMappingRepository extends JpaRepository<StationMapping, Long> {

    /**
     * Find a mapping by CzStation ID
     */
    Optional<StationMapping> findByCzStationId(Long czStationId);

    /**
     * Find a mapping by PkpStation ID
     */
    Optional<StationMapping> findByPkpStationId(Long pkpStationId);

    /**
     * Check if a mapping exists for a CzStation ID
     */
    boolean existsByCzStationId(Long czStationId);

    /**
     * Check if a mapping exists for a PkpStation ID
     */
    boolean existsByPkpStationId(Long pkpStationId);
}
