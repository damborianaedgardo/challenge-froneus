package com.froneus.dinosaur.application.service;

import com.froneus.dinosaur.application.port.out.DinosaurRepositoryPort;
import com.froneus.dinosaur.application.port.out.StatusChangePublisherPort;
import com.froneus.dinosaur.domain.model.Dinosaur;
import com.froneus.dinosaur.domain.model.DinosaurStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class DinosaurStatusRefreshServiceTest {

    private InMemoryDinosaurRepository repository;
    private RecordingPublisher publisher;
    private DinosaurStatusRefreshService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryDinosaurRepository();
        publisher = new RecordingPublisher();
        service = new DinosaurStatusRefreshService(repository, publisher);
    }

    @Test
    void shouldTransitionAliveDinosaursInside24HoursToEndangered() {
        Dinosaur dinosaur = repository.save(new Dinosaur(
                null,
                "Allosaurus",
                "Theropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.now().plusHours(8),
                DinosaurStatus.ALIVE
        ));

        int updated = service.refreshStatuses();

        Dinosaur persisted = repository.findById(dinosaur.getId()).orElseThrow();
        assertThat(updated).isEqualTo(1);
        assertThat(persisted.getStatus()).isEqualTo(DinosaurStatus.ENDANGERED);
        assertThat(publisher.messages).hasSize(1);
        assertThat(publisher.messages.get(0).newStatus()).isEqualTo(DinosaurStatus.ENDANGERED);
    }

    @Test
    void shouldTransitionAnyDinosaurAtExtinctionDateToExtinct() {
        Dinosaur dinosaur = repository.save(new Dinosaur(
                null,
                "Diplodocus",
                "Sauropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2026, 3, 31, 11, 0),
                DinosaurStatus.ENDANGERED
        ));

        int updated = service.refreshStatuses();

        Dinosaur persisted = repository.findById(dinosaur.getId()).orElseThrow();
        assertThat(updated).isEqualTo(1);
        assertThat(persisted.getStatus()).isEqualTo(DinosaurStatus.EXTINCT);
        assertThat(publisher.messages.get(0).newStatus()).isEqualTo(DinosaurStatus.EXTINCT);
    }

    @Test
    void shouldNotUpdateWhenNoDinosaurNeedsTransition() {
        repository.save(new Dinosaur(
                null,
                "Brachiosaurus",
                "Sauropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.now().plusDays(10),
                DinosaurStatus.ALIVE
        ));

        int updated = service.refreshStatuses();

        assertThat(updated).isEqualTo(0);
        assertThat(publisher.messages).isEmpty();
    }

    private static final class RecordingPublisher implements StatusChangePublisherPort {

        private final List<PublishedMessage> messages = new ArrayList<>();

        @Override
        public void publish(Long dinosaurId, DinosaurStatus newStatus, LocalDateTime timestamp) {
            messages.add(new PublishedMessage(dinosaurId, newStatus, timestamp));
        }
    }

    private record PublishedMessage(Long dinosaurId, DinosaurStatus newStatus, LocalDateTime timestamp) {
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
            return false;
        }

        @Override
        public boolean existsByNameAndIdNot(String name, Long dinosaurId) {
            return false;
        }

        @Override
        public void delete(Dinosaur dinosaur) {
            dinosaurs.removeIf(existing -> existing.getId().equals(dinosaur.getId()));
        }
    }
}
