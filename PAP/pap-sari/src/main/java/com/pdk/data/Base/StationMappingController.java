package com.pdk.data.Base;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/admin/station-mappings")
@RequiredArgsConstructor
public class StationMappingController {

    private final StationMappingRepository repository;


    @CrossOrigin
    @GetMapping
    @Transactional
    public List<StationMapping> getAllStationMappings() {
        return repository.findAll();
    }

    @CrossOrigin
    @Transactional
    @GetMapping("/")
    public StationMapping getById(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }




    @PostMapping
    @Transactional
    public StationMapping create(@RequestBody StationMapping mapping) {
        return repository.save(mapping);
    }

    @PutMapping("/{id}")
    public StationMapping update(@PathVariable Long id, @RequestBody StationMapping mapping) {
        mapping.setId(id);
        return repository.save(mapping);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}