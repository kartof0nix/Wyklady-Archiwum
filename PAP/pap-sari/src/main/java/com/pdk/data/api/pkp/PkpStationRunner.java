package com.pdk.data.api.pkp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.pdk.data.PKP.service.PkpStationImportService;

import lombok.RequiredArgsConstructor;

@Component
@Profile("station")
@RequiredArgsConstructor
public class PkpStationRunner implements CommandLineRunner {

    private final PkpStationImportService importService;

    @Override
    public void run(String... args) {
        importService.importStations();
    }
}