package com.pdk.data.api.pkp;

import com.pdk.data.PKP.service.PkpCommercialCategoryImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("commercial-categories")
@RequiredArgsConstructor
public class PkpCommercialCategoryRunner implements CommandLineRunner {

    private final PkpCommercialCategoryImportService service;

    @Override
    public void run(String... args) {
        service.importCommercialCategories();
    }
}