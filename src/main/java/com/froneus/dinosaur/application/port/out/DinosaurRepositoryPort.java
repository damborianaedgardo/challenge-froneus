package com.froneus.dinosaur.application.port.out;

import com.froneus.dinosaur.domain.model.Dinosaur;

import java.util.List;
import java.util.Optional;

public interface DinosaurRepositoryPort {
    Dinosaur save(Dinosaur dinosaur);
    List<Dinosaur> findAll();
    List<Dinosaur> findAllNotExtinct();
    Optional<Dinosaur> findById(Long dinosaurId);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long dinosaurId);
    void delete(Dinosaur dinosaur);
}
