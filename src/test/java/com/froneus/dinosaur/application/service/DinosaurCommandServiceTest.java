package com.froneus.dinosaur.application.service;

import com.froneus.dinosaur.application.command.CreateDinosaurCommand;
import com.froneus.dinosaur.application.command.UpdateDinosaurCommand;
import com.froneus.dinosaur.application.port.out.DinosaurRepositoryPort;
import com.froneus.dinosaur.domain.exception.BusinessRuleException;
import com.froneus.dinosaur.domain.exception.DinosaurNotFoundException;
import com.froneus.dinosaur.domain.model.Dinosaur;
import com.froneus.dinosaur.domain.model.DinosaurStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DinosaurCommandServiceTest {

    private InMemoryDinosaurRepository repository;
    private DinosaurCommandService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryDinosaurRepository();
        service = new DinosaurCommandService(repository);
    }

    @Test
    void shouldCreateDinosaurWithInitialAliveStatus() {
        Dinosaur dinosaur = service.create(new CreateDinosaurCommand(
                "Tyrannosaurus Rex",
                "Theropod",
                LocalDateTime.of(1902, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        ));

        assertThat(dinosaur.getId()).isNotNull();
        assertThat(dinosaur.getStatus()).isEqualTo(DinosaurStatus.ALIVE);
    }

    @Test
    void shouldRejectNonAliveInitialStatus() {
        assertThatThrownBy(() -> service.create(new CreateDinosaurCommand(
                "Velociraptor",
                "Theropod",
                LocalDateTime.of(1902, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 1, 0, 0),
                DinosaurStatus.ENDANGERED
        ))).isInstanceOf(BusinessRuleException.class)
                .hasMessage("The initial status must be ALIVE");
    }

    @Test
    void shouldRejectDuplicatedName() {
        service.create(new CreateDinosaurCommand(
                "Triceratops",
                "Ceratopsid",
                LocalDateTime.of(1902, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        ));

        assertThatThrownBy(() -> service.create(new CreateDinosaurCommand(
                "triceratops",
                "Ceratopsid",
                LocalDateTime.of(1903, 1, 1, 0, 0),
                LocalDateTime.of(2026, 2, 1, 0, 0),
                DinosaurStatus.ALIVE
        ))).isInstanceOf(BusinessRuleException.class)
                .hasMessage("Dinosaur name must be unique");
    }

    @Test
    void shouldRejectUpdatingExtinctDinosaur() {
        Dinosaur extinct = repository.save(new Dinosaur(
                null,
                "Ankylosaurus",
                "Ankylosaurid",
                LocalDateTime.of(1902, 1, 1, 0, 0),
                LocalDateTime.of(2025, 1, 1, 0, 0),
                DinosaurStatus.EXTINCT
        ));

        assertThatThrownBy(() -> service.update(extinct.getId(), new UpdateDinosaurCommand(
                "Ankylosaurus Updated",
                "Ankylosaurid",
                LocalDateTime.of(1902, 1, 1, 0, 0),
                LocalDateTime.of(2025, 1, 2, 0, 0)
        ))).isInstanceOf(BusinessRuleException.class)
                .hasMessage("An EXTINCT dinosaur cannot be modified");
    }

    @Test
    void shouldFailWhenDinosaurDoesNotExist() {
        assertThatThrownBy(() -> service.update(999L, new UpdateDinosaurCommand(
                "Stegosaurus",
                "Stegosaurid",
                LocalDateTime.of(1902, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 1, 0, 0)
        ))).isInstanceOf(DinosaurNotFoundException.class);
    }

    @Test
    void shouldUpdateDinosaur() {
        Dinosaur original = service.create(new CreateDinosaurCommand(
                "Original",
                "Theropod",
                LocalDateTime.of(1902, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        ));

        Dinosaur updated = service.update(original.getId(), new UpdateDinosaurCommand(
                "Updated",
                "Theropod",
                LocalDateTime.of(1903, 1, 1, 0, 0),
                LocalDateTime.of(2027, 1, 1, 0, 0)
        ));

        assertThat(updated.getId()).isEqualTo(original.getId());
        assertThat(updated.getName()).isEqualTo("Updated");
        assertThat(updated.getDiscoveryDate()).isEqualTo(LocalDateTime.of(1903, 1, 1, 0, 0));
    }

    @Test
    void shouldDeleteDinosaur() {
        Dinosaur created = service.create(new CreateDinosaurCommand(
                "Delete Target",
                "Theropod",
                LocalDateTime.of(1902, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        ));

        service.delete(created.getId());

        assertThat(repository.findById(created.getId())).isEmpty();
    }

    @Test
    void shouldFailDeletingNonExistingDinosaur() {
        assertThatThrownBy(() -> service.delete(123L))
                .isInstanceOf(DinosaurNotFoundException.class)
                .hasMessage("Dinosaur with id 123 was not found");
    }

    private static final class InMemoryDinosaurRepository implements DinosaurRepositoryPort {

        private final List<Dinosaur> dinosaurs = new ArrayList<>();
        private long sequence = 1L;

        @Override
        public Dinosaur save(Dinosaur dinosaur) {
            Dinosaur persisted = new Dinosaur(
                    dinosaur.getId() == null ? sequence++ : dinosaur.getId(),
                    dinosaur.getName(),
                    dinosaur.getSpecies(),
                    dinosaur.getDiscoveryDate(),
                    dinosaur.getExtinctionDate(),
                    dinosaur.getStatus()
            );
            dinosaurs.removeIf(existing -> existing.getId().equals(persisted.getId()));
            dinosaurs.add(persisted);
            return persisted;
        }

        @Override
        public List<Dinosaur> findAll() {
            return List.copyOf(dinosaurs);
        }

        @Override
        public List<Dinosaur> findAllNotExtinct() {
            return dinosaurs.stream().filter(dinosaur -> dinosaur.getStatus() != DinosaurStatus.EXTINCT).toList();
        }

        @Override
        public Optional<Dinosaur> findById(Long dinosaurId) {
            return dinosaurs.stream().filter(dinosaur -> dinosaur.getId().equals(dinosaurId)).findFirst();
        }

        @Override
        public boolean existsByName(String name) {
            return dinosaurs.stream().anyMatch(dinosaur -> dinosaur.getName().equalsIgnoreCase(name));
        }

        @Override
        public boolean existsByNameAndIdNot(String name, Long dinosaurId) {
            return dinosaurs.stream().anyMatch(dinosaur -> dinosaur.getName().equalsIgnoreCase(name) && !dinosaur.getId().equals(dinosaurId));
        }

        @Override
        public void delete(Dinosaur dinosaur) {
            dinosaurs.removeIf(existing -> existing.getId().equals(dinosaur.getId()));
        }
    }
}
