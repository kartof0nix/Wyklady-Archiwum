package com.pdk.data.PKP.service;

import com.pdk.data.PKP.*;
import com.pdk.data.PKP.dto.*;
import com.pdk.data.api.pkp.PkpApiSchedule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PkpScheduleImportService {

    private final PkpApiSchedule pkpApi;
    private final PkpStationRepository stationRepository;
    private final PkpScheduleRepository scheduleRepository;
    private final com.pdk.data.PKP.PkpRouteRepository routeRepository;

    @Transactional
    public void importSchedule() {

        PkpScheduleDto dto = pkpApi.getSchedule();

        /*
         * import stations from dictionaries
         */

        dto.getDictionaries()
                .getStations()
                .values()
                .forEach(stationDto -> {

                    if (stationRepository.findByRemoteId(
                            stationDto.getId()
                    ).isPresent()) {
                        return;
                    }

                    PkpStation station = new PkpStation();

                    station.setRemoteId(stationDto.getId());
                    station.setName(stationDto.getName());

                    stationRepository.save(station);
                });

        PkpSchedule schedule = new PkpSchedule();
        schedule.setGeneratedAt(dto.getGeneratedAt());

        Map<Long, PkpStation> stationCache = new HashMap<>();

        dto.getRoutes().forEach(routeDto -> {

            // ensure orderId uniqueness: remove existing routes with same orderId
            if (routeDto.getOrderId() != null) {
                try {
                    routeRepository.deleteByOrderId(routeDto.getOrderId());
                } catch (Exception e) {
                    // ignore if delete fails; fallback to continuing import
                }
            }

            PkpRoute route = new PkpRoute();

            route.setScheduleId(routeDto.getScheduleId());
            route.setOrderId(routeDto.getOrderId());
            route.setTrainOrderId(routeDto.getTrainOrderId());

            route.setCarrierCode(routeDto.getCarrierCode());
            route.setNationalNumber(routeDto.getNationalNumber());
            route.setCommercialCategorySymbol(
                    routeDto.getCommercialCategorySymbol()
            );

            route.setOperatingDates(
                    routeDto.getOperatingDates()
            );

            routeDto.getStations().forEach(stationDto -> {

                PkpStation station = stationCache.computeIfAbsent(
                        stationDto.getStationId(),
                        id -> stationRepository
                                .findByRemoteId(id)
                                .orElse(null)
                );

                if (station == null) {
                    return;
                }

                PkpRouteStation rs = new PkpRouteStation();

                rs.setStation(station);
                rs.setOrderNumber(stationDto.getOrderNumber());

                rs.setArrivalCommercialCategory(
                        stationDto.getArrivalCommercialCategory()
                );

                rs.setArrivalTrainNumber(
                        stationDto.getArrivalTrainNumber()
                );

                rs.setArrivalTime(
                        parseTimeSafe(stationDto.getArrivalTime())
                );

                rs.setDepartureCommercialCategory(
                        stationDto.getDepartureCommercialCategory()
                );

                rs.setDepartureTrainNumber(
                        stationDto.getDepartureTrainNumber()
                );

                rs.setDeparturePlatform(
                        stationDto.getDeparturePlatform()
                );

                rs.setDepartureTrack(
                        stationDto.getDepartureTrack()
                );

                rs.setDepartureTime(
                        parseTimeSafe(stationDto.getDepartureTime())
                );

                route.addStation(rs);
            });

            schedule.addRoute(route);
        });

        scheduleRepository.save(schedule);
    }

    private LocalTime parseTimeSafe(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return LocalTime.parse(value);
        } catch (Exception e) {
            return null;
        }
    }
}