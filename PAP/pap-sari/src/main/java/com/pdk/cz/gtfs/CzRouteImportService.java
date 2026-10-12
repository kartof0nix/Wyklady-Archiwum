package com.pdk.cz.gtfs;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.pdk.data.CZ.CzRoute;
import com.pdk.data.CZ.CzRouteRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class CzRouteImportService {

    private static final int BATCH_SIZE = 1000;

    private final CzRouteRepository repository;

    @Transactional
    public void importRoutes(
            Path gtfsDir,
            Set<String> railRouteIds
    ) throws Exception {

        log.info(
                "Rail route ids found: {}",
                railRouteIds.size()
        );

        Set<String> existingRouteIds =
                new HashSet<>(
                        repository.findAllRouteIds()
                );

        Path routesFile =
                gtfsDir.resolve("routes.txt");

        List<CzRoute> buffer =
                new ArrayList<>();

        int imported = 0;
        int processed = 0;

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
                return;
            }

            int routeIdIndex =
                    findColumn(header, "route_id");

            int shortNameIndex =
                    findColumn(header, "route_short_name");

            int longNameIndex =
                    findColumn(header, "route_long_name");

            int routeTypeIndex =
                    findColumn(header, "route_type");

            int agencyIdIndex =
                    findColumn(header, "agency_id");

            String[] line;

            while ((line =
                    reader.readNext()) != null) {

                processed++;

                if (processed % 10000 == 0) {

                    log.info(
                            "Processed {} routes",
                            processed
                    );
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

                routeId = routeId.trim();

                if (!railRouteIds.contains(
                        routeId
                )) {
                    continue;
                }

                if (existingRouteIds.contains(
                        routeId
                )) {
                    continue;
                }

                CzRoute route =
                        new CzRoute();

                route.setRouteId(routeId);

                route.setRouteShortName(
                        safe(
                                line,
                                shortNameIndex
                        )
                );

                route.setRouteLongName(
                        safe(
                                line,
                                longNameIndex
                        )
                );

                route.setRouteType(
                        safe(
                                line,
                                routeTypeIndex
                        )
                );

                route.setAgencyId(
                        safe(
                                line,
                                agencyIdIndex
                        )
                );

                buffer.add(route);

                imported++;

                if (buffer.size()
                        >= BATCH_SIZE) {

                    repository.saveAll(buffer);

                    repository.flush();

                    buffer.clear();

                    log.info(
                            "Imported {} routes",
                            imported
                    );
                }
            }
        }

        if (!buffer.isEmpty()) {

            repository.saveAll(buffer);

            repository.flush();
        }

        log.info(
                "Imported {} CZ rail routes",
                imported
        );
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