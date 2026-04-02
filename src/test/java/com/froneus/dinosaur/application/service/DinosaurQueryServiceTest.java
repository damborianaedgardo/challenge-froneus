package com.froneus.dinosaur.application.service;

import com.froneus.dinosaur.application.port.out.DinosaurRepositoryPort;
import com.froneus.dinosaur.domain.exception.DinosaurNotFoundException;
import com.froneus.dinosaur.domain.model.Dinosaur;
import com.froneus.dinosaur.domain.model.DinosaurStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DinosaurQueryServiceTest {

    @Mock
    private DinosaurRepositoryPort repository;

    @InjectMocks
    private DinosaurQueryService service;

    @Test
    void shouldFindAllDinosaurs() {
        Dinosaur dinosaur = new Dinosaur(
                1L, "Rex", "Theropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        );
        when(repository.findAll()).thenReturn(List.of(dinosaur));

        List<Dinosaur> result = service.findAll();

        assertThat(result).containsExactly(dinosaur);
    }

    @Test
    void shouldFindById() {
        Dinosaur dinosaur = new Dinosaur(
                1L, "Rex", "Theropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        );
        when(repository.findById(1L)).thenReturn(Optional.of(dinosaur));

        Dinosaur result = service.findById(1L);

        assertThat(result).isEqualTo(dinosaur);
    }

    @Test
    void shouldThrowWhenDinosaurNotFound() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(404L))
                .isInstanceOf(DinosaurNotFoundException.class)
                .hasMessage("Dinosaur with id 404 was not found");
    }
}
