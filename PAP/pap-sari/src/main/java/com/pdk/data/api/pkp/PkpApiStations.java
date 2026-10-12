package com.pdk.data.api.pkp;

import com.pdk.data.PKP.dto.PkpStationsDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.*;

@Component
public class PkpApiStations {

    private final RestClient restClient;

    public PkpApiStations(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<PkpStationsDto.StationDto> getStations() {
        // ą, ę, ń, ó, y, ź, x mają 0 wystąpień
        List<String> letters = List.of(
                "a","b","c","ć","d","e","f","g","h","i","j","k","l","ł",
                "m","n","o","p","r","s","ś","t","u","w","z","ż","v"
        );

        Map<Long, PkpStationsDto.StationDto> uniqueStations = new HashMap<>();
        int totalFetched = 0;

        for (String letter : letters) {

            String url = "/api/v1/dictionaries/stations?search=" + letter;
            System.out.println("\nCALLING: " + url);

            try {
                PkpStationsDto response = restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(PkpStationsDto.class);

                int countForLetter = 0;

                if (response != null && response.getStations() != null) {

                    countForLetter = response.getStations().size();
                    totalFetched += countForLetter;

                    for (PkpStationsDto.StationDto station : response.getStations()) {

                        if (station == null || station.getId() == null) {
                            continue;
                        }

                        uniqueStations.put(station.getId(), station);
                    }
                }

                System.out.println("Letter [" + letter + "] -> fetched: " + countForLetter);

                Thread.sleep(200);

            } catch (Exception e) {
                System.out.println("ERROR for letter: " + letter);
                e.printStackTrace();
            }
        }

        System.out.println("\n========== SUMMARY ==========");
        System.out.println("TOTAL FETCHED (with duplicates): " + totalFetched);
        System.out.println("TOTAL UNIQUE STATIONS: " + uniqueStations.size());

        return new ArrayList<>(uniqueStations.values());
    }
}