package com.froneus.dinosaur.adapter.in.rest;

import com.froneus.dinosaur.adapter.in.rest.dto.CreateDinosaurRequest;
import com.froneus.dinosaur.adapter.in.rest.dto.DinosaurResponse;
import com.froneus.dinosaur.adapter.in.rest.dto.UpdateDinosaurRequest;
import com.froneus.dinosaur.application.command.CreateDinosaurCommand;
import com.froneus.dinosaur.application.command.UpdateDinosaurCommand;
import com.froneus.dinosaur.domain.model.Dinosaur;
import com.froneus.dinosaur.domain.model.DinosaurStatus;
import org.springframework.stereotype.Component;

@Component
public class DinosaurMapper {

    public CreateDinosaurCommand toCommand(CreateDinosaurRequest request) {
        return new CreateDinosaurCommand(
                request.name(),
                request.species(),
                request.discoveryDate(),
                request.extinctionDate(),
                request.status()
        );
    }

    public UpdateDinosaurCommand toCommand(UpdateDinosaurRequest request) {
        return new UpdateDinosaurCommand(
                request.name(),
                request.species(),
                request.discoveryDate(),
                request.extinctionDate()
        );
    }

    public DinosaurResponse toResponse(Dinosaur dinosaur) {
        return new DinosaurResponse(
                dinosaur.getId(),
                dinosaur.getName(),
                dinosaur.getSpecies(),
                dinosaur.getDiscoveryDate(),
                dinosaur.getExtinctionDate(),
                dinosaur.getStatus()
        );
    }
}
