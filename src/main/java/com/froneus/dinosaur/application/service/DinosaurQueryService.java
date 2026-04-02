package com.froneus.dinosaur.application.service;

import com.froneus.dinosaur.application.port.in.GetDinosaurUseCase;
import com.froneus.dinosaur.application.port.out.DinosaurRepositoryPort;
import com.froneus.dinosaur.domain.exception.DinosaurNotFoundException;
import com.froneus.dinosaur.domain.model.Dinosaur;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@Slf4j
public class DinosaurQueryService implements GetDinosaurUseCase {

    private final DinosaurRepositoryPort dinosaurRepository;

    public DinosaurQueryService(DinosaurRepositoryPort dinosaurRepository) {
        this.dinosaurRepository = dinosaurRepository;
    }

    @Override
    public List<Dinosaur> findAll() {
        List<Dinosaur> dinosaurs = dinosaurRepository.findAll();
        log.info("Query all dinosaurs completed. total={}", dinosaurs.size());
        return dinosaurs;
    }

    @Override
    public Dinosaur findById(Long dinosaurId) {
        log.info("Query dinosaur by id. id={}", dinosaurId);
        Dinosaur dinosaur = dinosaurRepository.findById(dinosaurId)
                .orElseThrow(() -> new DinosaurNotFoundException(dinosaurId));
        log.info("Query dinosaur by id completed. id={}", dinosaurId);
        return dinosaur;
    }
}
