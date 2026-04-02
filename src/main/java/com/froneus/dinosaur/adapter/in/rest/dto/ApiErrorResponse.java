package com.froneus.dinosaur.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

public record ApiErrorResponse(
        @Schema(description = "Momento del error", example = "2026-03-31T14:00:00-03:00")
        OffsetDateTime timestamp,
        @Schema(description = "Codigo HTTP", example = "400")
        int status,
        @Schema(description = "Descripcion del error", example = "Bad Request")
        String error,
        @Schema(description = "Detalle de validaciones o reglas", example = "[\"name: must not be blank\"]")
        List<String> details
) {
}
