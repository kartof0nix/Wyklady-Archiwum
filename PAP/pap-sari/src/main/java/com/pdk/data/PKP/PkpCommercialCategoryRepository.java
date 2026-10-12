package com.pdk.data.PKP;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PkpCommercialCategoryRepository extends JpaRepository<PkpCommercialCategory, Long> {

    Optional<PkpCommercialCategory> findByCodeAndCarrierCode(String code, String carrierCode);
}