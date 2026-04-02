package com.froneus.dinosaur.application.command;

import com.froneus.dinosaur.domain.model.DinosaurStatus;

import java.time.LocalDateTime;

public record CreateDinosaurCommand(
        String name,
        String species,
        LocalDateTime discoveryDate,
        LocalDateTime extinctionDate,
        DinosaurStatus status
) {
}
