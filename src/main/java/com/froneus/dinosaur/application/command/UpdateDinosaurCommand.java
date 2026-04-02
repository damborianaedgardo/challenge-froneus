package com.froneus.dinosaur.application.command;

import java.time.LocalDateTime;

public record UpdateDinosaurCommand(
        String name,
        String species,
        LocalDateTime discoveryDate,
        LocalDateTime extinctionDate
) {
}
