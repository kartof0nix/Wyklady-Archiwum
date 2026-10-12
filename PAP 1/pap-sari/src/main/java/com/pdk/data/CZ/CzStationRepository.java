package com.pdk.data.CZ;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface CzStationRepository
        extends JpaRepository<CzStation, Long> {

    boolean existsByRemoteId(
            String remoteId
    );

    Optional<CzStation> findByRemoteId(
            String remoteId
    );

    @Query("""
            select s.remoteId
            from CzStation s
            where s.remoteId is not null
            """)
    List<String> findAllRemoteIds();
    List<CzStation> findAllByNameContaining(String name);

    
}