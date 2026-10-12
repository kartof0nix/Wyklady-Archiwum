package com.pdk.cz.gtfs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
@Slf4j
public class ZipExtractionService {

    public Path unzip(Path zipFile) throws Exception {

        Path outputDir =
                Files.createTempDirectory("spojenka-gtfs");

        try (InputStream fis = Files.newInputStream(zipFile);
             ZipInputStream zis = new ZipInputStream(fis)) {

            ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null) {

                Path entryPath =
                        outputDir.resolve(entry.getName());

                if (entry.isDirectory()) {

                    Files.createDirectories(entryPath);

                } else {

                    if (entryPath.getParent() != null) {

                        Files.createDirectories(
                                entryPath.getParent()
                        );
                    }

                    Files.copy(
                            zis,
                            entryPath,
                            StandardCopyOption.REPLACE_EXISTING
                    );
                }

                zis.closeEntry();
            }
        }

        return outputDir;
    }
}