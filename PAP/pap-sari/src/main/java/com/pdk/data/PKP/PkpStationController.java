package com.pdk.data.PKP;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/pkp-stations")
public class PkpStationController {

    private final PkpStationRepository repository;

    public PkpStationController(PkpStationRepository repository) {
        this.repository = repository;
    }

    @CrossOrigin
    @GetMapping
    public List<PkpStation> getAllStations() {
        return repository.findAll();
    }

    @CrossOrigin
    @GetMapping("/")
    public PkpStation getById(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }

    @CrossOrigin
    @GetMapping("/search")
    public List<PkpStation> findStations(@RequestParam("name") String name) {
        return repository.findAllByNameContaining(name);
        // return repository.findAll().orElse(null);
    }

    // @GetMapping("/remote/{remoteId}")
    // public PkpStation getByRemoteId(@PathVariable int remoteId) {
    //     return repository.findByRemoteId(remoteId);
    // }

    @PostMapping
    public PkpStation create(@RequestBody PkpStation station) {
        return repository.save(station);
    }

    @PutMapping("/{id}")
    public PkpStation update(@PathVariable Long id, @RequestBody PkpStation station) {
        station.setId(id);
        return repository.save(station);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}