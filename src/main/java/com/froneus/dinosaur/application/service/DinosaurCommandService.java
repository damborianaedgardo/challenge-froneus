package com.froneus.dinosaur.application.service;

import com.froneus.dinosaur.application.command.CreateDinosaurCommand;
import com.froneus.dinosaur.application.command.UpdateDinosaurCommand;
import com.froneus.dinosaur.application.port.in.CreateDinosaurUseCase;
import com.froneus.dinosaur.application.port.in.DeleteDinosaurUseCase;
import com.froneus.dinosaur.application.port.in.UpdateDinosaurUseCase;
import com.froneus.dinosaur.application.port.out.DinosaurRepositoryPort;
import com.froneus.dinosaur.domain.exception.BusinessRuleException;
import com.froneus.dinosaur.domain.exception.DinosaurNotFoundException;
import com.froneus.dinosaur.domain.model.Dinosaur;
import com.froneus.dinosaur.domain.model.DinosaurStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@Slf4j
public class DinosaurCommandService implements CreateDinosaurUseCase, UpdateDinosaurUseCase, DeleteDinosaurUseCase {

    private final DinosaurRepositoryPort dinosaurRepository;

    public DinosaurCommandService(DinosaurRepositoryPort dinosaurRepository) {
        this.dinosaurRepository = dinosaurRepository;
    }

    @Override
    public Dinosaur create(CreateDinosaurCommand command) {
        log.info("Creating dinosaur. name={}", command.name());
        validateInitialStatus(command.status());
        validateUniqueName(command.name(), null);

        Dinosaur dinosaur = Dinosaur.newDinosaur(
                command.name(),
                command.species(),
                command.discoveryDate(),
                command.extinctionDate()
        );

        Dinosaur saved = dinosaurRepository.save(dinosaur);
        log.info("Dinosaur created. id={} name={}", saved.getId(), saved.getName());
        return saved;
    }

    @Override
    public Dinosaur update(Long dinosaurId, UpdateDinosaurCommand command) {
        log.info("Updating dinosaur. id={} name={}", dinosaurId, command.name());
        Dinosaur dinosaur = dinosaurRepository.findById(dinosaurId)
                .orElseThrow(() -> new DinosaurNotFoundException(dinosaurId));

        validateUniqueName(command.name(), dinosaurId);
        dinosaur.updateDetails(
                command.name(),
                command.species(),
                command.discoveryDate(),
                command.extinctionDate()
        );

        Dinosaur saved = dinosaurRepository.save(dinosaur);
        log.info("Dinosaur updated. id={} status={}", saved.getId(), saved.getStatus());
        return saved;
    }

    @Override
    public void delete(Long dinosaurId) {
        log.info("Deleting dinosaur. id={}", dinosaurId);
        Dinosaur dinosaur = dinosaurRepository.findById(dinosaurId)
                .orElseThrow(() -> new DinosaurNotFoundException(dinosaurId));
        dinosaurRepository.delete(dinosaur);
        log.info("Dinosaur deleted. id={}", dinosaurId);
    }

    private void validateInitialStatus(DinosaurStatus status) {
        if (status != DinosaurStatus.ALIVE) {
            log.warn("Inital status is not ALIVE, {}", status);
            throw new BusinessRuleException("The initial status must be ALIVE");
        }
    }

    private void validateUniqueName(String name, Long dinosaurId) {
        boolean exists = dinosaurId == null
                ? dinosaurRepository.existsByName(name)
                : dinosaurRepository.existsByNameAndIdNot(name, dinosaurId);

        if (exists) {
            log.warn("Duplicate dinosaur name detected. name={} id={}", name, dinosaurId);
            throw new BusinessRuleException("Dinosaur name must be unique");
        }
    }
}
