package com.froneus.dinosaur.adapter.in.rest;

import com.froneus.dinosaur.adapter.in.rest.dto.CreateDinosaurRequest;
import com.froneus.dinosaur.adapter.in.rest.dto.DinosaurResponse;
import com.froneus.dinosaur.adapter.in.rest.dto.UpdateDinosaurRequest;
import com.froneus.dinosaur.application.command.CreateDinosaurCommand;
import com.froneus.dinosaur.application.command.UpdateDinosaurCommand;
import com.froneus.dinosaur.application.port.in.CreateDinosaurUseCase;
import com.froneus.dinosaur.application.port.in.DeleteDinosaurUseCase;
import com.froneus.dinosaur.application.port.in.GetDinosaurUseCase;
import com.froneus.dinosaur.application.port.in.UpdateDinosaurUseCase;
import com.froneus.dinosaur.domain.model.Dinosaur;
import com.froneus.dinosaur.domain.model.DinosaurStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DinosaurControllerTest {

    @Mock
    private CreateDinosaurUseCase createDinosaurUseCase;
    @Mock
    private GetDinosaurUseCase getDinosaurUseCase;
    @Mock
    private UpdateDinosaurUseCase updateDinosaurUseCase;
    @Mock
    private DeleteDinosaurUseCase deleteDinosaurUseCase;
    @Mock
    private DinosaurMapper dinosaurMapper;

    private DinosaurController controller;

    @BeforeEach
    void setUp() {
        controller = new DinosaurController(
                createDinosaurUseCase,
                getDinosaurUseCase,
                updateDinosaurUseCase,
                deleteDinosaurUseCase,
                dinosaurMapper
        );
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/dinosaur");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    void shouldCreateDinosaur() {
        CreateDinosaurRequest request = new CreateDinosaurRequest(
                "Rex", "Theropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        );
        CreateDinosaurCommand command = new CreateDinosaurCommand(
                "Rex", "Theropod",
                request.discoveryDate(),
                request.extinctionDate(),
                DinosaurStatus.ALIVE
        );
        Dinosaur created = new Dinosaur(
                1L, "Rex", "Theropod",
                request.discoveryDate(),
                request.extinctionDate(),
                DinosaurStatus.ALIVE
        );
        DinosaurResponse response = new DinosaurResponse(
                1L, "Rex", "Theropod",
                request.discoveryDate(),
                request.extinctionDate(),
                DinosaurStatus.ALIVE
        );

        when(dinosaurMapper.toCommand(request)).thenReturn(command);
        when(createDinosaurUseCase.create(command)).thenReturn(created);
        when(dinosaurMapper.toResponse(created)).thenReturn(response);

        ResponseEntity<DinosaurResponse> result = controller.create(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getHeaders().getLocation()).isNotNull();
        assertThat(result.getBody()).isEqualTo(response);
    }

    @Test
    void shouldFindAll() {
        Dinosaur dinosaur = dinosaur(1L, "Rex");
        DinosaurResponse response = response(1L, "Rex");
        when(getDinosaurUseCase.findAll()).thenReturn(List.of(dinosaur));
        when(dinosaurMapper.toResponse(dinosaur)).thenReturn(response);

        List<DinosaurResponse> result = controller.findAll();

        assertThat(result).containsExactly(response);
    }

    @Test
    void shouldFindById() {
        Dinosaur dinosaur = dinosaur(2L, "Spino");
        DinosaurResponse response = response(2L, "Spino");
        when(getDinosaurUseCase.findById(2L)).thenReturn(dinosaur);
        when(dinosaurMapper.toResponse(dinosaur)).thenReturn(response);

        DinosaurResponse result = controller.findById(2L);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void shouldUpdate() {
        UpdateDinosaurRequest request = new UpdateDinosaurRequest(
                "Updated", "Theropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2031, 1, 1, 0, 0)
        );
        UpdateDinosaurCommand command = new UpdateDinosaurCommand(
                "Updated", "Theropod",
                request.discoveryDate(),
                request.extinctionDate()
        );
        Dinosaur updated = dinosaur(1L, "Updated");
        DinosaurResponse response = response(1L, "Updated");

        when(dinosaurMapper.toCommand(request)).thenReturn(command);
        when(updateDinosaurUseCase.update(1L, command)).thenReturn(updated);
        when(dinosaurMapper.toResponse(updated)).thenReturn(response);

        DinosaurResponse result = controller.update(1L, request);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void shouldDelete() {
        ResponseEntity<Void> result = controller.delete(5L);

        verify(deleteDinosaurUseCase).delete(5L);
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    private static Dinosaur dinosaur(Long id, String name) {
        return new Dinosaur(
                id,
                name,
                "Theropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        );
    }

    private static DinosaurResponse response(Long id, String name) {
        return new DinosaurResponse(
                id,
                name,
                "Theropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        );
    }
}
