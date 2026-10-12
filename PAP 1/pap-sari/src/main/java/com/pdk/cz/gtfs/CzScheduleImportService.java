package com.pdk.cz.gtfs;

import com.pdk.data.CZ.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CzScheduleImportService {

    private final CzStationRepository
            stationRepository;

    private final CzCalendarRepository
            calendarRepository;

    private final CzRouteRepository
            routeRepository;

    private final CzRouteStationRepository
            routeStationRepository;

    private final GtfsRailFilterService
            railFilterService;

    public void importSchedule(
            Path gtfsDir
    ) throws Exception {

        log.info("Cleaning old schedules...");

        routeStationRepository.deleteAll();
        routeRepository.deleteAll();

        Map<String, CzStation> stationMap =
                new HashMap<>();

        for (CzStation station :
                stationRepository.findAll()) {

            stationMap.put(
                    normalizeStopId(
                            station.getRemoteId()
                    ),
                    station
            );
        }

        log.info(
                "Preloaded stations: {}",
                stationMap.size()
        );

        Map<String, CzCalendar> calendarMap =
                new HashMap<>();

        for (CzCalendar calendar :
                calendarRepository.findAll()) {

            calendarMap.put(
                    calendar.getServiceId(),
                    calendar
            );
        }

        log.info(
                "Preloaded calendars: {}",
                calendarMap.size()
        );

        /*
         * LOAD RAIL ROUTES
         */

        Set<String> railRouteIds =
                railFilterService.loadRailRouteIds(
                        gtfsDir
                );

        log.info(
                "Rail route ids loaded: {}",
                railRouteIds.size()
        );

        /*
         * LOAD TRIPS
         */

        Map<String, CzRoute> routeMap =
                new HashMap<>();

        Path tripsFile =
                gtfsDir.resolve("trips.txt");

        try (BufferedReader reader =
                     Files.newBufferedReader(tripsFile)) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts =
                        line.split(",", -1);

                if (parts.length < 3) {
                    continue;
                }

                String routeId =
                        parts[0].trim();

                if (!railRouteIds.contains(
                        routeId
                )) {
                    continue;
                }

                String tripId =
                        parts[1].trim();

                String serviceId =
                        parts[2].trim();

                CzRoute route =
                        new CzRoute();

                route.setRouteId(routeId);
                route.setTripId(tripId);
                route.setServiceId(serviceId);

                route.setCalendar(
                        calendarMap.get(serviceId)
                );

                routeMap.put(
                        tripId,
                        route
                );
            }
        }

        log.info(
                "Loaded rail trips: {}",
                routeMap.size()
        );

        log.info(
                "Saving {} routes...",
                routeMap.size()
        );

        routeRepository.saveAll(
                routeMap.values()
        );

        log.info("Routes saved");

        /*
         * RELOAD SAVED ROUTES
         */

        Map<String, CzRoute> savedRoutes =
                new HashMap<>();

        for (CzRoute route :
                routeRepository.findAll()) {

            savedRoutes.put(
                    route.getTripId(),
                    route
            );
        }

        /*
         * LOAD STOP TIMES
         */

        List<CzRouteStation> routeStations =
                new ArrayList<>();

        Path stopTimesFile =
                gtfsDir.resolve("stop_times.txt");

        int processed = 0;
        int matched = 0;

        try (BufferedReader reader =
                     Files.newBufferedReader(stopTimesFile)) {

            String line;

            while ((line = reader.readLine()) != null) {

                processed++;

                if (processed % 1_000_000 == 0) {

                    log.info(
                            "Processed {} stop_times",
                            processed
                    );
                }

                String[] parts =
                        line.split(",", -1);

                if (parts.length < 5) {
                    continue;
                }

                /*
                 * stop_times.txt:
                 * trip_id,stop_id,arrival_time,
                 * departure_time,stop_sequence
                 */

                String tripId =
                        parts[0].trim();

                CzRoute route =
                        savedRoutes.get(tripId);

                if (route == null) {
                    continue;
                }

                String stopId =
                        normalizeStopId(
                                parts[1].trim()
                        );

                CzStation station =
                        stationMap.get(stopId);

                if (station == null) {
                    continue;
                }

                matched++;

                String arrival =
                        parts[2].trim();

                String departure =
                        parts[3].trim();

                String sequence =
                        parts[4].trim();

                CzRouteStation rs =
                        new CzRouteStation();

                rs.setRoute(route);

                rs.setStation(station);

                rs.setOrderNumber(
                        Integer.parseInt(sequence)
                );

                rs.setArrivalTime(
                        parseTime(arrival)
                );

                rs.setDepartureTime(
                        parseTime(departure)
                );

                routeStations.add(rs);
            }
        }

        log.info(
                "Matched stop_times: {}",
                matched
        );

        log.info(
                "Saving {} route stations...",
                routeStations.size()
        );

        routeStationRepository.saveAll(
                routeStations
        );

        log.info(
                "Schedule import finished"
        );
    }

    private String normalizeStopId(
            String stopId
    ) {

        int idx =
                stopId.indexOf(".P");

        if (idx > 0) {
            return stopId.substring(0, idx);
        }

        return stopId;
    }

    private LocalTime parseTime(
            String value
    ) {

        try {

            String[] p =
                    value.split(":");

            int h =
                    Integer.parseInt(p[0]);

            int m =
                    Integer.parseInt(p[1]);

            int s =
                    Integer.parseInt(p[2]);

            h = h % 24;

            return LocalTime.of(h, m, s);

        } catch (Exception e) {

            return null;
        }
    }
}