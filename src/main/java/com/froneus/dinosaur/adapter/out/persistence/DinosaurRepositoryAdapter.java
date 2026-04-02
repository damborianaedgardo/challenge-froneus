package com.froneus.dinosaur.adapter.out.persistence;

import com.froneus.dinosaur.application.port.out.DinosaurRepositoryPort;
import com.froneus.dinosaur.domain.model.Dinosaur;
import com.froneus.dinosaur.domain.model.DinosaurStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class DinosaurRepositoryAdapter implements DinosaurRepositoryPort {

    private final SpringDataDinosaurRepository repository;
    private final DinosaurPersistenceMapper mapper;

    public DinosaurRepositoryAdapter(SpringDataDinosaurRepository repository, DinosaurPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Dinosaur save(Dinosaur dinosaur) {
        DinosaurJpaEntity saved = repository.save(mapper.toEntity(dinosaur));
        log.debug("Dinosaur persisted. id={} status={}", saved.getId(), saved.getStatus());
        return mapper.toDomain(saved);
    }

    @Override
    public List<Dinosaur> findAll() {
        List<Dinosaur> dinosaurs = repository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
        log.debug("Repository findAll completed. total={}", dinosaurs.size());
        return dinosaurs;
    }

    @Override
    public List<Dinosaur> findAllNotExtinct() {
        List<Dinosaur> dinosaurs = repository.findByStatusNot(DinosaurStatus.EXTINCT).stream()
                .map(mapper::toDomain)
                .toList();
        log.debug("Repository findAllNotExtinct completed. total={}", dinosaurs.size());
        return dinosaurs;
    }

    @Override
    public Optional<Dinosaur> findById(Long dinosaurId) {
        Optional<Dinosaur> dinosaur = repository.findById(dinosaurId).map(mapper::toDomain);
        log.debug("Repository findById completed. id={} found={}", dinosaurId, dinosaur.isPresent());
        return dinosaur;
    }

    @Override
    public boolean existsByName(String name) {
        boolean exists = repository.existsByNameIgnoreCase(name.trim());
        log.debug("Repository existsByName completed. name={} exists={}", name, exists);
        return exists;
    }

    @Override
    public boolean existsByNameAndIdNot(String name, Long dinosaurId) {
        boolean exists = repository.existsByNameIgnoreCaseAndIdNot(name.trim(), dinosaurId);
        log.debug("Repository existsByNameAndIdNot completed. name={} id={} exists={}", name, dinosaurId, exists);
        return exists;
    }

    @Override
    public void delete(Dinosaur dinosaur) {
        repository.deleteById(dinosaur.getId());
        log.debug("Dinosaur deleted from repository. id={}", dinosaur.getId());
    }
}
