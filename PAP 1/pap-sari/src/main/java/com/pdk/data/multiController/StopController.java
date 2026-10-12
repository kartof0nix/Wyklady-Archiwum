package com.pdk.data.multiController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.pdk.data.Base.Stop;
import com.pdk.data.Base.StopDto;

@RestController
@RequestMapping("/stops")
public class StopController {
    
    private final StopDAO stopDAO;

    public StopController(StopDAO stopDAO){
        this.stopDAO = stopDAO;
    }

    @Transactional(readOnly = true)
    @GetMapping
    public List<StopDto> getAll() {
        return stopDAO.findAll().stream()
                .map(Stop::toDto)
                .toList();
    }
    @Transactional(readOnly = true)
    @GetMapping("/{id}")
    public StopDto getById(@PathVariable Long id) {
        return stopDAO.findById(id)
                .map(Stop::toDto)
                .orElse(null);
    }
    @Transactional(readOnly = true)
    @GetMapping("/station/{stationId}")
    public List<StopDto> getByStation(
            @PathVariable Long stationId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime time
        ) {
        var acrtalTime = time != null ? time : LocalTime.now();
        var actualDate = date != null ? date : LocalDate.now();
        var res = new ArrayList<>(stopDAO.findByStationAndDateTime(stationId, actualDate, acrtalTime).stream()
                .filter(stop -> stop.isStopOnDate(actualDate))
                .toList());
    
        res.removeIf(stop -> (stop.getDepartureTime() != null && stop.getDepartureTime().isBefore(acrtalTime)) || (stop.getArrivalTime() != null && stop.getArrivalTime().isBefore(acrtalTime)));
        res.sort((a, b) -> {
            LocalTime aTime = a.getDepartureTime() != null ? a.getDepartureTime() : a.getArrivalTime();
            LocalTime bTime = b.getDepartureTime() != null ? b.getDepartureTime() : b.getArrivalTime();
            return aTime.compareTo(bTime);
        });
        return res.subList(0, Integer.min(res.size(), 50)).stream().map(Stop::toDto)
                .toList();
    }
}
