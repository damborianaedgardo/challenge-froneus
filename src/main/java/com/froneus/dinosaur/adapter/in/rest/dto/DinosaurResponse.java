package com.froneus.dinosaur.adapter.in.rest.dto;

import com.froneus.dinosaur.domain.model.DinosaurStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record DinosaurResponse(
        @Schema(description = "Identificador unico", example = "1")
        Long id,
        @Schema(description = "Nombre del dinosaurio", example = "Tyrannosaurus Rex")
        String name,
        @Schema(description = "Especie del dinosaurio", example = "Tyrannosaurus")
        String species,
        @Schema(description = "Fecha y hora del descubrimiento", example = "1902-08-12T10:00:00")
        LocalDateTime discoveryDate,
        @Schema(description = "Fecha y hora estimada de extincion", example = "2030-12-31T23:59:00")
        LocalDateTime extinctionDate,
        @Schema(description = "Estado actual", example = "ALIVE")
        DinosaurStatus status
) {
}
