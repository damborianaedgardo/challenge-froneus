package com.froneus.dinosaur.adapter.in.rest.dto;

import com.froneus.dinosaur.domain.model.DinosaurStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateDinosaurRequest(
        @NotBlank
        @Schema(description = "Nombre del dinosaurio", example = "Tyrannosaurus Rex")
        String name,
        @NotBlank
        @Schema(description = "Especie del dinosaurio", example = "Tyrannosaurus")
        String species,
        @NotNull
        @Schema(description = "Fecha y hora del descubrimiento", example = "1902-08-12T10:00:00")
        LocalDateTime discoveryDate,
        @NotNull
        @Schema(description = "Fecha y hora estimada de extincion", example = "2030-12-31T23:59:00")
        LocalDateTime extinctionDate,
        @NotNull
        @Schema(description = "Estado inicial del dinosaurio", example = "ALIVE")
        DinosaurStatus status
) {
}
