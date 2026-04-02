package com.froneus.dinosaur.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UpdateDinosaurRequest(
        @NotBlank
        @Schema(description = "Nombre del dinosaurio", example = "Triceratops Prime")
        String name,
        @NotBlank
        @Schema(description = "Especie del dinosaurio", example = "Triceratops")
        String species,
        @NotNull
        @Schema(description = "Fecha y hora del descubrimiento", example = "1887-06-01T09:30:00")
        LocalDateTime discoveryDate,
        @NotNull
        @Schema(description = "Fecha y hora estimada de extincion", example = "2031-01-10T12:00:00")
        LocalDateTime extinctionDate
) {
}
