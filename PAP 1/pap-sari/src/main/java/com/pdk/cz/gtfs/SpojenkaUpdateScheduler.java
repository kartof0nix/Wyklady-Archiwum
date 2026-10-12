package com.pdk.cz.gtfs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SpojenkaUpdateScheduler {

    private final SpojenkaImportService importService;

    @Scheduled(cron = "0 0 5 * * *")
    public void update() {

        log.info("Starting Spojenka GTFS update...");

        try {

            importService.refreshStations();

        } catch (Exception e) {

            log.error("Spojenka update failed", e);
        }
    }
}