package com.pdk.cz.gtfs;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

@Service
@Slf4j
public class GtfsRailFilterService {

    /*
     * GTFS route_type:
     *
     * 0 Tram
     * 1 Metro
     * 2 Rail
     * 3 Bus
     */

    public Set<String> loadRailRouteIds(
            Path gtfsDir
    ) throws Exception {

        Path routesFile =
                gtfsDir.resolve("routes.txt");

        Set<String> routeIds =
                new HashSet<>();

        try (
                BufferedReader br =
                        Files.newBufferedReader(
                                routesFile
                        );

                CSVReader reader =
                        new CSVReaderBuilder(br)
                                .build()
        ) {

            String[] header =
                    reader.readNext();

            if (header == null) {
                return routeIds;
            }

            int routeIdIndex =
                    findColumn(
                            header,
                            "route_id"
                    );

            int routeTypeIndex =
                    findColumn(
                            header,
                            "route_type"
                    );

            String[] line;

            while ((line =
                    reader.readNext()) != null) {

                String routeType =
                        safe(
                                line,
                                routeTypeIndex
                        );

                /*
                 * Railway types
                 */

                if (
                        !"2".equals(routeType)
                                && !"100".equals(routeType)
                                && !"109".equals(routeType)
                ) {
                    continue;
                }

                String routeId =
                        safe(
                                line,
                                routeIdIndex
                        );

                if (routeId == null ||
                        routeId.isBlank()) {

                    continue;
                }

                routeIds.add(
                        routeId.trim()
                );
            }
        }

        log.info(
                "Rail routes: {}",
                routeIds.size()
        );

        routeIds.stream()
                .findFirst()
                .ifPresent(first ->
                        log.info(
                                "First rail route: {}",
                                first
                        )
                );

        return routeIds;
    }

    public Set<String> getRailRouteIds(
            Path gtfsDir
    ) throws Exception {

        return loadRailRouteIds(gtfsDir);
    }

    public Set<String> getRailTripIds(
            Path gtfsDir,
            Set<String> railRouteIds
    ) throws Exception {

        Path tripsFile =
                gtfsDir.resolve("trips.txt");

        Set<String> tripIds =
                new HashSet<>();

        try (
                BufferedReader br =
                        Files.newBufferedReader(
                                tripsFile
                        );

                CSVReader reader =
                        new CSVReaderBuilder(br)
                                .build()
        ) {

            String[] header =
                    reader.readNext();

            if (header == null) {
                return tripIds;
            }

            int routeIdIndex =
                    findColumn(
                            header,
                            "route_id"
                    );

            int tripIdIndex =
                    findColumn(
                            header,
                            "trip_id"
                    );

            String[] line;

            while ((line =
                    reader.readNext()) != null) {

                String routeId =
                        safe(
                                line,
                                routeIdIndex
                        );

                if (!railRouteIds.contains(
                        routeId
                )) {
                    continue;
                }

                String tripId =
                        safe(
                                line,
                                tripIdIndex
                        );

                if (tripId == null ||
                        tripId.isBlank()) {

                    continue;
                }

                tripIds.add(
                        tripId.trim()
                );
            }
        }

        log.info(
                "Rail trips: {}",
                tripIds.size()
        );

        tripIds.stream()
                .findFirst()
                .ifPresent(first ->
                        log.info(
                                "First rail trip: {}",
                                first
                        )
                );

        return tripIds;
    }

    public Set<String> getRailStopIds(
            Path gtfsDir
    ) throws Exception {

        Set<String> railRouteIds =
                loadRailRouteIds(gtfsDir);

        Set<String> railTripIds =
                getRailTripIds(
                        gtfsDir,
                        railRouteIds
                );

        Path stopTimesFile =
                gtfsDir.resolve(
                        "stop_times.txt"
                );

        Set<String> stopIds =
                new HashSet<>();

        try (
                BufferedReader br =
                        Files.newBufferedReader(
                                stopTimesFile
                        );

                CSVReader reader =
                        new CSVReaderBuilder(br)
                                .build()
        ) {

            String[] header =
                    reader.readNext();

            if (header == null) {
                return stopIds;
            }

            int tripIdIndex =
                    findColumn(
                            header,
                            "trip_id"
                    );

            int stopIdIndex =
                    findColumn(
                            header,
                            "stop_id"
                    );

            String[] line;

            while ((line =
                    reader.readNext()) != null) {

                String tripId =
                        safe(
                                line,
                                tripIdIndex
                        );

                if (!railTripIds.contains(
                        tripId
                )) {
                    continue;
                }

                String stopId =
                        safe(
                                line,
                                stopIdIndex
                        );

                if (stopId == null ||
                        stopId.isBlank()) {

                    continue;
                }

                stopIds.add(
                        normalizeStopId(
                                stopId.trim()
                        )
                );
            }
        }

        log.info(
                "Rail stop ids: {}",
                stopIds.size()
        );

        stopIds.stream()
                .findFirst()
                .ifPresent(first ->
                        log.info(
                                "First rail stop: {}",
                                first
                        )
                );

        return stopIds;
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

    private int findColumn(
            String[] header,
            String name
    ) {

        for (int i = 0;
             i < header.length;
             i++) {

            if (name.equalsIgnoreCase(
                    header[i].trim()
            )) {

                return i;
            }
        }

        return -1;
    }

    private String safe(
            String[] arr,
            int index
    ) {

        if (arr == null) {
            return null;
        }

        if (index < 0 ||
                index >= arr.length) {

            return null;
        }

        return arr[index];
    }
}