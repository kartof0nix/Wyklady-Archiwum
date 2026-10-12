package com.pdk.data.multiController;

import com.pdk.data.PKP.*;
import com.pdk.data.Base.ConnectionResultDto;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Service
public class PkpConnectionService {

    private final PkpRouteRepository routeRepository;
    private static final Logger LOG = Logger.getLogger(PkpConnectionService.class.getName());
    public PkpConnectionService(PkpRouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }
    @Transactional
    public List<ConnectionResultDto> searchConnections(Long startStationId, Long endStationId, LocalTime searchTime, LocalDate searchDate) {
        LOG.info("Searching PKP connections from " + startStationId + " to " + endStationId + " at " + searchTime + " on date " + searchDate);
        List<PkpRoute> routes = routeRepository.findConnections(startStationId, endStationId, searchTime);
        List<ConnectionResultDto> results = new ArrayList<>();

        for (PkpRoute route : routes) {
            // Wyciągamy szczegóły stacji startowej i końcowej dla TEJ konkretnej trasy
            PkpRouteStation startPoint = route.getStations().stream()
                    .filter(s -> s.getStation().getId().equals(startStationId))
                    .findFirst().orElse(null);

            PkpRouteStation endPoint = route.getStations().stream()
                    .filter(s -> s.getStation().getId().equals(endStationId))
                    .findFirst().orElse(null);

            if(!route.isOnDate(searchDate)) {
                continue;
            }
            LOG.info("Found route " + route.getId() + " with start point " + (startPoint != null ? startPoint.getStation().getName() : "null") + " and end point " + (endPoint != null ? endPoint.getStation().getName() : "null" + "at date" + route.getSchedule().getPeriodFrom() ));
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