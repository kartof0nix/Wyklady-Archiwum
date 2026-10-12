package com.pdk.cz.gtfs;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.pdk.data.CZ.CzStation;
import com.pdk.data.CZ.CzStationRepository;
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
public class CzStationImportService {

    private static final int BATCH_SIZE = 1000;

    private final CzStationRepository repository;

    @Transactional
    public void importStations(
            Path gtfsDir,
            Set<String> railStopIds
    ) throws Exception {

        log.info(
                "Train stop ids found: {}",
                railStopIds.size()
        );

        Set<String> existingIds =
                new HashSet<>(
                        repository.findAllRemoteIds()
                );

        Path stopsFile =
                gtfsDir.resolve("stops.txt");

        List<CzStation> buffer =
                new ArrayList<>();

        int imported = 0;
        int processed = 0;

        try (
                BufferedReader br =
                        Files.newBufferedReader(
                                stopsFile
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

            log.info("STOPS columns loaded");

            int stopIdIndex =
                    findColumn(header, "stop_id");

            int stopNameIndex =
                    findColumn(header, "stop_name");

            int stopLatIndex =
                    findColumn(header, "stop_lat");

            int stopLonIndex =
                    findColumn(header, "stop_lon");

            String[] line;

            while ((line =
                    reader.readNext()) != null) {

                processed++;

                if (processed % 10000 == 0) {

                    log.info(
                            "Processed {} stops",
                            processed
                    );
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

                if (!railStopIds.contains(
                        stopId
                )) {
                    continue;
                }

                if (existingIds.contains(
                        stopId
                )) {
                    continue;
                }

                CzStation station =
                        new CzStation();

                station.setRemoteId(stopId);

                station.setName(
                        safe(
                                line,
                                stopNameIndex
                        )
                );

                station.setLatitude(
                        parseDouble(
                                safe(
                                        line,
                                        stopLatIndex
                                )
                        )
                );

                station.setLongitude(
                        parseDouble(
                                safe(
                                        line,
                                        stopLonIndex
                                )
                        )
                );

                buffer.add(station);

                imported++;

                if (buffer.size()
                        >= BATCH_SIZE) {

                    repository.saveAll(buffer);

                    repository.flush();

                    buffer.clear();

                    log.info(
                            "Imported {} stations",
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
                "Imported {} CZ rail stations",
                imported
        );
    }

    private Double parseDouble(
            String value
    ) {

        try {

            if (value == null ||
                    value.isBlank()) {

                return null;
            }

            return Double.parseDouble(value);

        } catch (Exception e) {

            return null;
        }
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