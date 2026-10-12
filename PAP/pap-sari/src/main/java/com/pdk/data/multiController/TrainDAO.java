package com.pdk.data.multiController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.pdk.data.Base.Train;
import com.pdk.data.CZ.CzRoute;
import com.pdk.data.CZ.CzRouteRepository;
import com.pdk.data.PKP.PkpRoute;
import com.pdk.data.PKP.PkpRouteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrainDAO {

    private final PkpRouteRepository pkpRouteRepository;
    private final CzRouteRepository czRouteRepository;

    private List<Train> mergeTrains(List<PkpRoute> a, List<CzRoute> b){
        var res = new ArrayList<Train>();
        for(Train s : a){
            res.add(s);
        }
        for(Train s : b){
            res.add(s);
        }
        //Remove Duplicate ids
        // Set<Long> seenIds = new HashSet<>();
        // res.removeIf(train -> !seenIds.add(train.get()));
        return res.subList(0, Integer.min(res.size(), 50));
    }

    public List<Train> findAll(){
        var a = this.pkpRouteRepository.findAll();
        var b = this.czRouteRepository.findAll();
        return mergeTrains(a, b);
    }

    public Optional<Train> findById(Long id) {
        Optional<PkpRoute> a = this.pkpRouteRepository.findById(id);
        Optional<CzRoute> b = this.czRouteRepository.findById(id - Train.CZ_ID_OFFSET);
        return util.mergeOptionals(List.of( a , b));
    }    

}
