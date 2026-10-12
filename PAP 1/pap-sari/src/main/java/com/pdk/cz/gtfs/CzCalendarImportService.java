package com.pdk.cz.gtfs;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.pdk.data.CZ.CzCalendar;
import com.pdk.data.CZ.CzCalendarRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CzCalendarImportService {

    private final CzCalendarRepository repository;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    @Transactional
    public void importCalendar(Path gtfsDir)
            throws Exception {

        Path file =
                gtfsDir.resolve("calendar.txt");

        List<CzCalendar> batch =
                new ArrayList<>();

        try (
                BufferedReader br =
                        Files.newBufferedReader(file);

                CSVReader reader =
                        new CSVReaderBuilder(br)
                                .build()
        ) {
                reader.readNext();
            String[] line;

            while ((line = reader.readNext())
                    != null) {

                CzCalendar c =
                        CzCalendar.builder()
                                .serviceId(line[0])

                                .monday(
                                        parseBool(line[1])
                                )

                                .tuesday(
                                        parseBool(line[2])
                                )

                                .wednesday(
                                        parseBool(line[3])
                                )

                                .thursday(
                                        parseBool(line[4])
                                )

                                .friday(
                                        parseBool(line[5])
                                )

                                .saturday(
                                        parseBool(line[6])
                                )

                                .sunday(
                                        parseBool(line[7])
                                )

                                .startDate(
                                        LocalDate.parse(
                                                line[8],
                                                FORMATTER
                                        )
                                )

                                .endDate(
                                        LocalDate.parse(
                                                line[9],
                                                FORMATTER
                                        )
                                )

                                .build();

                batch.add(c);

                if (batch.size() >= 1000) {

                    repository.saveAll(batch);

                    batch.clear();
                }
            }
        }

        if (!batch.isEmpty()) {

            repository.saveAll(batch);
        }

        log.info("Imported calendars");
    }

    private Boolean parseBool(
            String value
    ) {

        return "1".equals(value);
    }
}