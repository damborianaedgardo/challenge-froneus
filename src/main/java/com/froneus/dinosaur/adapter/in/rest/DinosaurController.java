package com.froneus.dinosaur.adapter.in.rest;

import com.froneus.dinosaur.adapter.in.rest.dto.CreateDinosaurRequest;
import com.froneus.dinosaur.adapter.in.rest.dto.DinosaurResponse;
import com.froneus.dinosaur.adapter.in.rest.dto.UpdateDinosaurRequest;
import com.froneus.dinosaur.application.port.in.CreateDinosaurUseCase;
import com.froneus.dinosaur.application.port.in.DeleteDinosaurUseCase;
import com.froneus.dinosaur.application.port.in.GetDinosaurUseCase;
import com.froneus.dinosaur.application.port.in.UpdateDinosaurUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/dinosaur")
@Slf4j
@Tag(name = "Dinosaurs", description = "CRUD de dinosaurios")
public class DinosaurController {

    private final CreateDinosaurUseCase createDinosaurUseCase;
    private final GetDinosaurUseCase getDinosaurUseCase;
    private final UpdateDinosaurUseCase updateDinosaurUseCase;
    private final DeleteDinosaurUseCase deleteDinosaurUseCase;
    private final DinosaurMapper dinosaurMapper;

    public DinosaurController(CreateDinosaurUseCase createDinosaurUseCase,
                              GetDinosaurUseCase getDinosaurUseCase,
                              UpdateDinosaurUseCase updateDinosaurUseCase,
                              DeleteDinosaurUseCase deleteDinosaurUseCase,
                              DinosaurMapper dinosaurMapper) {
        this.createDinosaurUseCase = createDinosaurUseCase;
        this.getDinosaurUseCase = getDinosaurUseCase;
        this.updateDinosaurUseCase = updateDinosaurUseCase;
        this.deleteDinosaurUseCase = deleteDinosaurUseCase;
        this.dinosaurMapper = dinosaurMapper;
    }

    @PostMapping
    @Operation(
            summary = "Crear dinosaurio",
            description = "Crea un dinosaurio con estado inicial ALIVE",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos del dinosaurio",
                    content = @Content(
                            schema = @Schema(implementation = CreateDinosaurRequest.class),
                            examples = @ExampleObject(
                                    name = "CreateDinosaur",
                                    summary = "Ejemplo valido",
                                    value = "{\"name\":\"Tyrannosaurus Rex\",\"species\":\"Tyrannosaurus\",\"discoveryDate\":\"1902-08-12T10:00:00\",\"extinctionDate\":\"2030-12-31T23:59:00\",\"status\":\"ALIVE\"}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Dinosaurio creado",
                    content = @Content(schema = @Schema(implementation = DinosaurResponse.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud invalida"),
            @ApiResponse(responseCode = "422", description = "Regla de negocio violada")
    })
    public ResponseEntity<DinosaurResponse> create(@Valid @RequestBody CreateDinosaurRequest request) {
        log.info("Create dinosaur request received. name={}", request.name());
        var created = createDinosaurUseCase.create(dinosaurMapper.toCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        log.info("Dinosaur created successfully. id={}", created.getId());

        return ResponseEntity.created(location).body(dinosaurMapper.toResponse(created));
    }

    @GetMapping
    @Operation(summary = "Listar dinosaurios", description = "Obtiene todos los dinosaurios registrados")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de dinosaurios",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = DinosaurResponse.class))))
    })
    public List<DinosaurResponse> findAll() {
        log.info("Find all dinosaurs request received.");
        List<DinosaurResponse> response = getDinosaurUseCase.findAll().stream()
                .map(dinosaurMapper::toResponse)
                .toList();
        log.info("Find all dinosaurs completed. total={}", response.size());
        return response;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener dinosaurio por id", description = "Devuelve un dinosaurio por su identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dinosaurio encontrado",
                    content = @Content(schema = @Schema(implementation = DinosaurResponse.class))),
            @ApiResponse(responseCode = "404", description = "Dinosaurio no encontrado")
    })
    public DinosaurResponse findById(@Parameter(description = "Id del dinosaurio", example = "1") @PathVariable Long id) {
        log.info("Find dinosaur by id request received. id={}", id);
        DinosaurResponse response = dinosaurMapper.toResponse(getDinosaurUseCase.findById(id));
        log.info("Find dinosaur by id completed. id={}", id);
        return response;
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar dinosaurio",
            description = "Actualiza nombre, especie y fechas del dinosaurio",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos actualizados",
                    content = @Content(
                            schema = @Schema(implementation = UpdateDinosaurRequest.class),
                            examples = @ExampleObject(
                                    name = "UpdateDinosaur",
                                    summary = "Ejemplo valido",
                                    value = "{\"name\":\"Triceratops Prime\",\"species\":\"Triceratops\",\"discoveryDate\":\"1887-06-01T09:30:00\",\"extinctionDate\":\"2031-01-10T12:00:00\"}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dinosaurio actualizado",
                    content = @Content(schema = @Schema(implementation = DinosaurResponse.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud invalida"),
            @ApiResponse(responseCode = "404", description = "Dinosaurio no encontrado"),
            @ApiResponse(responseCode = "422", description = "Regla de negocio violada")
    })
    public DinosaurResponse update(@Parameter(description = "Id del dinosaurio", example = "1") @PathVariable Long id,
                                   @Valid @RequestBody UpdateDinosaurRequest request) {
        log.info("Update dinosaur request received. id={} name={}", id, request.name());
        DinosaurResponse response = dinosaurMapper.toResponse(updateDinosaurUseCase.update(id, dinosaurMapper.toCommand(request)));
        log.info("Dinosaur updated successfully. id={}", id);
        return response;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar dinosaurio", description = "Elimina un dinosaurio por id")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Dinosaurio eliminado"),
            @ApiResponse(responseCode = "404", description = "Dinosaurio no encontrado")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Id del dinosaurio", example = "1") @PathVariable Long id) {
        log.info("Delete dinosaur request received. id={}", id);
        deleteDinosaurUseCase.delete(id);
        log.info("Dinosaur deleted successfully. id={}", id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
