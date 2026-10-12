package com.pdk.data.PKP;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PkpStationRepository extends JpaRepository<PkpStation, Long> {

    Optional<PkpStation> findByRemoteId(Long remoteId);
    List<PkpStation> findAllByNameContaining(String name);
}