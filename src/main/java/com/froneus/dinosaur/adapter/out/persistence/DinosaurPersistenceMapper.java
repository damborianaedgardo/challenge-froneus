package com.froneus.dinosaur.adapter.out.persistence;

import com.froneus.dinosaur.domain.model.Dinosaur;
import org.springframework.stereotype.Component;

@Component
public class DinosaurPersistenceMapper {

    public Dinosaur toDomain(DinosaurJpaEntity entity) {
        return new Dinosaur(
                entity.getId(),
                entity.getName(),
                entity.getSpecies(),
                entity.getDiscoveryDate(),
                entity.getExtinctionDate(),
                entity.getStatus()
        );
    }

    public DinosaurJpaEntity toEntity(Dinosaur dinosaur) {
        DinosaurJpaEntity entity = new DinosaurJpaEntity();
        entity.setId(dinosaur.getId());
        entity.setName(dinosaur.getName());
        entity.setSpecies(dinosaur.getSpecies());
        entity.setDiscoveryDate(dinosaur.getDiscoveryDate());
        entity.setExtinctionDate(dinosaur.getExtinctionDate());
        entity.setStatus(dinosaur.getStatus());
        return entity;
    }
}
