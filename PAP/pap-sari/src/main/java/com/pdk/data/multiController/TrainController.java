package com.pdk.data.multiController;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pdk.data.Base.Train;
import com.pdk.data.Base.TrainDto;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/train")
public class TrainController{
    private final TrainDAO trainDAO;

    public TrainController(TrainDAO trainDAO){
        this.trainDAO = trainDAO;
    }

    @Transactional(readOnly = true)
    @GetMapping("/{id}")
    public TrainDto getById(@PathVariable Long id) {
        return trainDAO.findById(id)
                .map(Train::toDto)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    @GetMapping
    public List<TrainDto> getAll() {
        return trainDAO.findAll().stream()
                .map(Train::toDto)
                .toList();
    }

} 
