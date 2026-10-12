package com;

import com.pdk.cz.gtfs.SpojenkaImportService;
import com.pdk.data.PKP.service.PkpScheduleImportService;
import com.pdk.data.PKP.service.PkpStationImportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SpringBootConsoleApplication
        implements CommandLineRunner {

    @Autowired
    PkpStationImportService stationImportService;

    @Autowired
    PkpScheduleImportService pkpScheduleImportService;

    @Autowired
    SpojenkaImportService spojenkaImportService;

    private static final Logger LOG =
            LoggerFactory.getLogger(SpringBootConsoleApplication.class);

    public static void main(String[] args) {

        LOG.info("STARTING THE APPLICATION");

        SpringApplication.run(
                SpringBootConsoleApplication.class,
                args
        );

        LOG.info("APPLICATION FINISHED");
    }

    @Override
    public void run(String... args) throws Exception {

        LOG.info("EXECUTING : command line runner");
                LOG.info("EXECUTING : command line runner");

        for (int i = 0; i < args.length; ++i) {
            LOG.info("args[{}]: {}", i, args[i]);
        }
        boolean importSpojenka = false;
        boolean importPkpStations = false;
        boolean importPkpSchedule = false;
        for (String arg : args) {
            switch (arg) {
                case "--import-cz" -> importSpojenka = true;
                case "--import-pl-stations" -> importPkpStations = true;
                case "--import-pl-schedule" -> importPkpSchedule = true;
            }
        }
        if (importSpojenka) {
            LOG.info("Starting Spojenka import...");
            spojenkaImportService.refreshStations();
        }
        if (importPkpStations) {
            LOG.info("Starting PKP stations import...");
            stationImportService.importStations();
        }
        if (importPkpSchedule) {
            LOG.info("Starting PKP schedule import...");
            pkpScheduleImportService.importSchedule();
        }

        LOG.info("Imports finished");
    }

}