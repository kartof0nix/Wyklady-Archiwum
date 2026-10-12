package com.pdk.data.multiController;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pdk.data.Base.Station;
import com.pdk.data.Base.StationDto;

@RestController
@RequestMapping("/stations")
public class StationController {
    
    private final StationDAO stationDAO;

    public StationController(StationDAO stationDAO){
        this.stationDAO = stationDAO;
    }

    @GetMapping
    @Transactional(readOnly = true)

    public List<StationDto> getAll() {
        return stationDAO.findAll().stream()
                .map(Station::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public StationDto getById(@PathVariable Long id) {
        return stationDAO.findById(id)
                .map(Station::toDto)
                .orElse(null);
    }

    @GetMapping("/search")
    @Transactional(readOnly = true)
    public List<StationDto> getSearch(String name){
        return stationDAO.findAllByNameContaining(name).stream()
                .map(Station::toDto)
                .toList();
    }
   
}
