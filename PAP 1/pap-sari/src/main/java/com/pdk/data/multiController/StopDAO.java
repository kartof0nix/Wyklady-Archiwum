package com.pdk.data.multiController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.pdk.data.Base.Station;
import com.pdk.data.Base.Stop;
import com.pdk.data.CZ.CzRouteStation;
import com.pdk.data.CZ.CzRouteStationRepository;
import com.pdk.data.PKP.PkpRouteStation;
import com.pdk.data.PKP.PkpRouteStationRepository;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StopDAO {
    private final PkpRouteStationRepository pkpRouteStationRepository;
    private final CzRouteStationRepository czRouteStationRepository;
    private final static Logger LOG = LoggerFactory.getLogger(StopDAO.class.getName());
    private List<Stop> mergeStops(List<PkpRouteStation> a, List<CzRouteStation> b){
        var res = new ArrayList<Stop>();
        for(Stop s : a){
            res.add(s);
        }
        for(Stop s : b){
            res.add(s);
        }
        return res;
    }



    public List<Stop> findAll(){
        var a = this.pkpRouteStationRepository.findAll();
        var b = this.czRouteStationRepository.findAll();
        return mergeStops(a, b);
    }    
    public Optional<Stop> findById(long Id){
        Optional<? extends Stop> a = this.pkpRouteStationRepository.findById(Id);
        Optional<? extends Stop> b = this.czRouteStationRepository.findById(Id);
        return util.mergeOptionals(List.of(a, b));
    }
    public List<Stop>  findByStation(long Id){
        // var res = new ArrayList<Stop>();
        if(Id < Station.CZ_ID_OFFSET){
            // LOG.info("Finding stops for station id " + Id + " in PKP database");
            return this.pkpRouteStationRepository.findByStation_Id(Id).stream().map(stop -> (Stop) stop).toList();
        } else {
            LOG.info("Finding stops for station id " + (Id - Station.CZ_ID_OFFSET) + " in CZ database");
            return this.czRouteStationRepository.findByStation_Id(Id - Station.CZ_ID_OFFSET).stream().map(stop -> (Stop) stop).toList();
        }
    }

    public List<Stop> findByStationAndDateTime(Long Id, LocalDate date, LocalTime time, Pageable page){

        if(Id < Station.CZ_ID_OFFSET){
            // PKP: departure-time based
            return this.pkpRouteStationRepository.findByStation_IdAndRoute_OperatingDatesAndDepartureTimeAfterOrderByDepartureTimeAsc(Id, date, time, page).stream().map(stop -> (Stop) stop).toList();
        } else {
            // CZ: fallback to simple query (CZ repository currently lacks departure-time specific query)
            LOG.info("Finding stops for station id " + (Id - Station.CZ_ID_OFFSET) + " in CZ database");
            return this.czRouteStationRepository.findByStation_Id(Id - Station.CZ_ID_OFFSET).stream().map(stop -> (Stop) stop).toList();
        }
    }

    public List<Stop> findByStationAndDateTime(Long Id, LocalDate date, LocalTime time){
        Pageable limit = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "departureTime"));
        return findByStationAndDateTime(Id, date, time, limit);
    }

    // arrival-time based search (new)
    public List<Stop> findArrivalsByStationAndDateTime(Long Id, LocalDate date, LocalTime time, Pageable page){
        if(Id < Station.CZ_ID_OFFSET){
            return this.pkpRouteStationRepository.findByStation_IdAndRoute_OperatingDatesAndArrivalTimeAfterOrderByArrivalTimeAsc(Id, date, time, page).stream().map(stop -> (Stop) stop).toList();
        } else {
            LOG.info("Finding arrivals for station id " + (Id - Station.CZ_ID_OFFSET) + " in CZ database");
            return this.czRouteStationRepository.findByStation_IdAndRoute_OperatingDatesAndArrivalTimeAfterOrderByArrivalTimeAsc(Id - Station.CZ_ID_OFFSET, date, time, page).stream().map(stop -> (Stop) stop).toList();
        }
    }

    public List<Stop> findArrivalsByStationAndDateTime(Long Id, LocalDate date, LocalTime time){
        Pageable limit = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "arrivalTime"));
        return findArrivalsByStationAndDateTime(Id, date, time, limit);
    }
}
