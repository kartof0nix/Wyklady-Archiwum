package com.pdk.data.PKP;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PkpCarrierRepository extends JpaRepository<PkpCarrier, Long> {

    Optional<PkpCarrier> findByCode(String code);
}