package com.pdk.data.multiController;

import com.pdk.data.Base.ConnectionResultDto;
import com.pdk.data.Base.Station;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ConnectionDAO {
    private final PkpConnectionService pkpConnectionService;
    private final CzConnectionService czConnectionService;
    private static final Logger LOG = LoggerFactory.getLogger(ConnectionDAO.class);
    public ConnectionDAO(PkpConnectionService pkpConnectionService, CzConnectionService czConnectionService) {
        this.pkpConnectionService = pkpConnectionService;
        this.czConnectionService = czConnectionService;
    }

    @Transactional
    public List<ConnectionResultDto> findAllConnections(Long fromStationId, Long toStationId, LocalTime time, LocalDate date, Integer limit) {
        if(date == null){
            date = LocalDate.now();
        }
        LOG.info("Searching connections from " + fromStationId + " to " + toStationId + " at " + time + " on date " + date);
        List<ConnectionResultDto> combinedResults = new ArrayList<>();
        try {
            List<ConnectionResultDto> pkpResults = pkpConnectionService.searchConnections(fromStationId - Station.PKP_ID_OFFSET, toStationId - Station.PKP_ID_OFFSET, time, date);

            if (pkpResults != null) {
                combinedResults.addAll(pkpResults);
            }

            List<ConnectionResultDto> czResults = czConnectionService.searchConnections(fromStationId - Station.CZ_ID_OFFSET, toStationId - Station.CZ_ID_OFFSET, time, date);
            if (czResults != null) {
                combinedResults.addAll(czResults);
            }


        }
        catch (Exception e) {

        }
        combinedResults.sort((c1, c2) -> c1.getDepartureTime().compareTo(c2.getDepartureTime()));
        return combinedResults.subList(0, Integer.min(combinedResults.size(), limit));
    }
}
