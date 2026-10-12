package com.pdk.data.CZ;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CzCalendarRepository
        extends JpaRepository<CzCalendar, Long> {

    Optional<CzCalendar>
    findByServiceId(String serviceId);
}