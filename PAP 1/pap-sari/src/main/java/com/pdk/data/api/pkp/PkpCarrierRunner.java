package com.pdk.data.api.pkp;

import com.pdk.data.PKP.service.PkpCarrierImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("carrier")
@RequiredArgsConstructor
public class PkpCarrierRunner implements CommandLineRunner {

    private final PkpCarrierImportService service;

    @Override
    public void run(String... args) {
        service.importCarriers();
    }
}