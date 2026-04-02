package com.froneus.dinosaur.application.port.in;

import com.froneus.dinosaur.domain.model.Dinosaur;

import java.util.List;

public interface GetDinosaurUseCase {
    List<Dinosaur> findAll();
    Dinosaur findById(Long dinosaurId);
}
