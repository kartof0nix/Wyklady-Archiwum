package com.pdk.data.multiController;

import com.pdk.data.Base.ConnectionResultDto;
import com.pdk.data.Base.MultiConnectionDto;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/connections")
public class ConnectionController {

    private final ConnectionDAO connectionDAO;
    private final ConnectionEngine connectionEngine;

    public ConnectionController(ConnectionDAO connectionDAO, ConnectionEngine connectionEngine) {
        this.connectionDAO = connectionDAO;
        this.connectionEngine = connectionEngine;
    }

    @CrossOrigin
    @GetMapping("/search2")
    public List<MultiConnectionDto> search2(
        @RequestParam("fromStationId") Long fromStationId,
            @RequestParam("toStationId") Long toStationId,
            @RequestParam("time") @DateTimeFormat(pattern = "HH:mm:ss.SSSS") LocalTime time,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam(value = "limit", defaultValue = "10") Long limit)
            {

        return connectionEngine.findMultipleEalriestConnections(fromStationId, toStationId, time, date, limit);
    }
    
    @CrossOrigin
    @GetMapping("/search")
    public List<ConnectionResultDto> search(
            @RequestParam("fromStationId") Long fromStationId,
            @RequestParam("toStationId") Long toStationId,
            @RequestParam("time") @DateTimeFormat(pattern = "HH:mm:ss.SSSS") LocalTime time,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit)
            {

        return connectionDAO.findAllConnections(fromStationId, toStationId, time, date, limit);
    }
}