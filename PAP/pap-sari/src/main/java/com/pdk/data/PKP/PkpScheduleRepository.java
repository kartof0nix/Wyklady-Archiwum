package com.pdk.data.PKP;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PkpScheduleRepository extends JpaRepository<PkpSchedule, Long> {
}