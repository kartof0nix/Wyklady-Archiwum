package com.pdk.cz.gtfs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
@Slf4j
public class SpojenkaDownloadService {

    private static final String URL =
            "https://www.spojenka.cz/jrdata/jizdnirady-gtfs.zip";

    public Path downloadZip() throws Exception {

        Path tempFile =
                Files.createTempFile("spojenka-gtfs", ".zip");

        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

        HttpResponse<InputStream> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofInputStream()
                );

        log.info("HTTP status: {}", response.statusCode());

        Files.copy(
                response.body(),
                tempFile,
                StandardCopyOption.REPLACE_EXISTING
        );

        log.info(
                "Downloaded file size: {} bytes",
                Files.size(tempFile)
        );

        return tempFile;
    }
}