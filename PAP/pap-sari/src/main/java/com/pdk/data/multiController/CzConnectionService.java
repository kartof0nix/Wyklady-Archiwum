package com.pdk.data.multiController;

import com.pdk.data.CZ.*;
import com.pdk.data.Base.ConnectionResultDto;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CzConnectionService {

    private final CzRouteRepository routeRepository;

    public CzConnectionService(CzRouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }
    @Transactional
    public List<ConnectionResultDto> searchConnections(Long startStationId, Long endStationId, LocalTime searchTime, LocalDate searchDate) {
        List<CzRoute> routes = routeRepository.findConnections(startStationId, endStationId, searchTime);
        List<ConnectionResultDto> results = new ArrayList<>();

        for (CzRoute route : routes) {
            // Wyciągamy szczegóły stacji startowej i końcowej dla TEJ konkretnej trasy
            CzRouteStation startPoint = route.getStations().stream()
                    .filter(s -> s.getStation().getId().equals(startStationId))
                    .findFirst().orElse(null);

            CzRouteStation endPoint = route.getStations().stream()
                    .filter(s -> s.getStation().getId().equals(endStationId))
                    .findFirst().orElse(null);
            if(!route.isOnDate(searchDate)) {
                continue;
            }
            if (startPoint != null && endPoint != null) {
                results.add(new ConnectionResultDto(
                        route.getId(),
                        // startPoint.getDepartureTrainNumber(),
                        // route.getCarrierCode(),
                        // route.getCommercialCategorySymbol(),
                        startPoint.getLocalStationId(),
                        startPoint.getDepartureTime(),
                        startPoint.getPlatform(),
                        startPoint.getTrack(),
                        endPoint.getRemoteStationId(),
                        endPoint.getArrivalTime(),
                        new ArrayList<>()
                ));
            }
        }
        return results;
    }
}