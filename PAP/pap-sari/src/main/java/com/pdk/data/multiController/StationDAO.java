package com.pdk.data.multiController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.pdk.data.Base.Station;
import com.pdk.data.CZ.CzStation;
import com.pdk.data.CZ.CzStationRepository;
import com.pdk.data.PKP.PkpStation;
import com.pdk.data.PKP.PkpStationRepository;
@Service
public class StationDAO {
    private final PkpStationRepository pkp_repository;
    private final CzStationRepository cz_repository;


    public StationDAO(PkpStationRepository repository, CzStationRepository czStationRepository) {
        this.cz_repository = czStationRepository;
        this.pkp_repository = repository;
    }

    private List<Station> mergeStations(List<PkpStation> a, List<CzStation> b){
        var res = new ArrayList<Station>();
        for(Station s : a){
            res.add(s);
        }
        for(Station s : b){
            res.add(s);
        }
        // Remove Duplicate ids
        // Set<Long> seenIds = new java.util.HashSet<>();
        // res.removeIf(station -> !seenIds.add(station.getPkpId()));
        return res.subList(0, Integer.min(res.size(), 50));
    }

    public List<Station> findAllByNameContaining(String name){
        var a = this.pkp_repository.findAllByNameContaining(name);
        var b = this.cz_repository.findAllByNameContaining(name);
        return mergeStations(a, b);
    }

    public List<Station> findAll(){
        var a = this.pkp_repository.findAll();
        var b = this.cz_repository.findAll();
        return mergeStations(a, b);
    }

    public Optional<Station> findById(Long Id){
        Optional<? extends Station> a = this.pkp_repository.findByRemoteId(Id - Station.PKP_ID_OFFSET);
        Optional<? extends Station> b = this.cz_repository.findById(Id - Station.CZ_ID_OFFSET);
        return util.mergeOptionals(List.of(a, b));
    }

}
