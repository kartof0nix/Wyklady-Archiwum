package com.pdk.cz.gtfs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpojenkaImportService {

    private final JdbcTemplate jdbcTemplate;

    private final SpojenkaDownloadService
            downloadService;

    private final ZipExtractionService
            zipExtractionService;

    private final GtfsRailFilterService
            gtfsRailFilterService;

    private final CzStationImportService
            stationImportService;

    private final CzCalendarImportService
            calendarImportService;

    private final CzRouteImportService
            routeImportService;

    private final CzScheduleImportService
            scheduleImportService;

    public void refreshStations()
            throws Exception {

        /*
         * CLEAN DATABASE
         */

        log.info("Cleaning old GTFS tables...");

        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=0");

        jdbcTemplate.execute("TRUNCATE TABLE cz_route_station");
        jdbcTemplate.execute("TRUNCATE TABLE cz_route");
        jdbcTemplate.execute("TRUNCATE TABLE cz_station");
        jdbcTemplate.execute("TRUNCATE TABLE cz_service_calendar");
        jdbcTemplate.execute("TRUNCATE TABLE cz_schedule");

        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=1");

        log.info("Old GTFS tables cleaned");

        /*
         * DOWNLOAD ZIP
         */

        Path zip =
                downloadService.downloadZip();

        log.info(
                "ZIP downloaded: {}",
                zip
        );

        /*
         * EXTRACT ZIP
         */

        Path extracted =
                zipExtractionService.unzip(zip);

        log.info(
                "ZIP extracted to: {}",
                extracted
        );

        /*
         * FIND GTFS DIRECTORY
         */

        Path gtfsDir =
                findGtfsDirectory(extracted);

        log.info(
                "GTFS directory found: {}",
                gtfsDir
        );

        /*
         * RAIL ROUTES
         */

        Set<String> railRouteIds =
                gtfsRailFilterService
                        .getRailRouteIds(
                                gtfsDir
                        );

        log.info(
                "Rail route ids found: {}",
                railRouteIds.size()
        );

        /*
         * IMPORT ROUTES
         */

        routeImportService.importRoutes(
                gtfsDir,
                railRouteIds
        );

        /*
         * RAIL STOPS
         */

        Set<String> railStopIds =
                gtfsRailFilterService
                        .getRailStopIds(
                                gtfsDir
                        );

        log.info(
                "Rail stop ids found: {}",
                railStopIds.size()
        );

        /*
         * IMPORT CALENDARS
         */

        calendarImportService.importCalendar(
                gtfsDir
        );

        /*
         * IMPORT STATIONS
         */

        stationImportService.importStations(
                gtfsDir,
                railStopIds
        );

        /*
         * IMPORT SCHEDULE
         */

        scheduleImportService.importSchedule(
                gtfsDir
        );

        log.info(
                "CZ GTFS import finished"
        );
    }

    private Path findGtfsDirectory(
            Path extracted
    ) throws Exception {

        try (Stream<Path> stream =
                     Files.walk(extracted)) {

            return stream
                    .filter(
                            Files::isRegularFile
                    )
                    .filter(path ->
                            path.getFileName()
                                    .toString()
                                    .equals(
                                            "routes.txt"
                                    )
                    )
                    .findFirst()
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "routes.txt not found"
                            )
                    )
                    .getParent();
        }
    }
}