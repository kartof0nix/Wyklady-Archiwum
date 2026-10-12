package com.pdk.data.PKP.service;

import com.pdk.data.PKP.PkpStation;
import com.pdk.data.PKP.PkpStationRepository;
import com.pdk.data.PKP.dto.PkpStationsDto;
import com.pdk.data.api.pkp.PkpApiStations;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PkpStationImportService {

    private final PkpApiStations pkpApi;
    private final PkpStationRepository repository;

    public void importStations() {

        List<PkpStationsDto.StationDto> stations = pkpApi.getStations();

        if (stations == null || stations.isEmpty()) return;

        List<PkpStation> existing = repository.findAll();
        Map<Long, PkpStation> cache = new HashMap<>();

        for (PkpStation s : existing) {
            cache.put(s.getRemoteId(), s);
        }

        for (PkpStationsDto.StationDto dto : stations) {

            if (dto == null || dto.getId() == null) continue;

            PkpStation entity = cache.get(dto.getId());

            if (entity == null) {
                entity = new PkpStation();
                entity.setRemoteId(dto.getId());
                cache.put(dto.getId(), entity);
            }

            entity.setName(dto.getName());
        }

        repository.saveAll(cache.values());
    }
}