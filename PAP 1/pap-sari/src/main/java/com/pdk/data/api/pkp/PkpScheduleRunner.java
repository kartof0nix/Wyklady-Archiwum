package com.pdk.data.api.pkp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.pdk.data.PKP.service.PkpScheduleImportService;

import lombok.RequiredArgsConstructor;

@Component
@Profile("schedule")
@RequiredArgsConstructor
public class PkpScheduleRunner implements CommandLineRunner {

    private final PkpScheduleImportService service;

    @Override
    public void run(String... args) {
        service.importSchedule();
    }
}