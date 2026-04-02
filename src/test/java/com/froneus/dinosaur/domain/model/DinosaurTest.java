package com.froneus.dinosaur.domain.model;

import com.froneus.dinosaur.domain.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DinosaurTest {

    @Test
    void shouldCreateNewDinosaurWithAliveStatusAndTrimmedFields() {
        LocalDateTime discovery = LocalDateTime.of(1900, 1, 1, 0, 0);
        LocalDateTime extinction = LocalDateTime.of(2030, 1, 1, 0, 0);

        Dinosaur dinosaur = Dinosaur.newDinosaur("  Rex  ", "  Theropod  ", discovery, extinction);

        assertThat(dinosaur.getId()).isNull();
        assertThat(dinosaur.getStatus()).isEqualTo(DinosaurStatus.ALIVE);
        assertThat(dinosaur.getName()).isEqualTo("Rex");
        assertThat(dinosaur.getSpecies()).isEqualTo("Theropod");
    }

    @Test
    void shouldUpdateDetailsWhenDinosaurIsNotExtinct() {
        Dinosaur dinosaur = new Dinosaur(
                1L,
                "Rex",
                "Theropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.ENDANGERED
        );

        dinosaur.updateDetails(
                " Rex Updated ",
                " Theropod Updated ",
                LocalDateTime.of(1901, 1, 1, 0, 0),
                LocalDateTime.of(2031, 1, 1, 0, 0)
        );

        assertThat(dinosaur.getName()).isEqualTo("Rex Updated");
        assertThat(dinosaur.getSpecies()).isEqualTo("Theropod Updated");
        assertThat(dinosaur.getDiscoveryDate()).isEqualTo(LocalDateTime.of(1901, 1, 1, 0, 0));
        assertThat(dinosaur.getExtinctionDate()).isEqualTo(LocalDateTime.of(2031, 1, 1, 0, 0));
    }

    @Test
    void shouldRejectUpdateForExtinctDinosaur() {
        Dinosaur dinosaur = new Dinosaur(
                1L,
                "Rex",
                "Theropod",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.EXTINCT
        );

        assertThatThrownBy(() -> dinosaur.updateDetails(
                "Rex Updated",
                "Theropod",
                LocalDateTime.of(1901, 1, 1, 0, 0),
                LocalDateTime.of(2031, 1, 1, 0, 0)
        )).isInstanceOf(BusinessRuleException.class)
                .hasMessage("An EXTINCT dinosaur cannot be modified");
    }

    @Test
    void shouldMarkEndangeredOnlyFromAlive() {
        Dinosaur alive = new Dinosaur(
                1L, "A", "B",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.ALIVE
        );
        Dinosaur endangered = new Dinosaur(
                2L, "C", "D",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.ENDANGERED
        );

        assertThat(alive.markEndangered()).isTrue();
        assertThat(alive.getStatus()).isEqualTo(DinosaurStatus.ENDANGERED);
        assertThat(endangered.markEndangered()).isFalse();
    }

    @Test
    void shouldMarkExtinctUnlessAlreadyExtinct() {
        Dinosaur endangered = new Dinosaur(
                1L, "A", "B",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.ENDANGERED
        );
        Dinosaur extinct = new Dinosaur(
                2L, "C", "D",
                LocalDateTime.of(1900, 1, 1, 0, 0),
                LocalDateTime.of(2030, 1, 1, 0, 0),
                DinosaurStatus.EXTINCT
        );

        assertThat(endangered.markExtinct()).isTrue();
        assertThat(endangered.getStatus()).isEqualTo(DinosaurStatus.EXTINCT);
        assertThat(extinct.markExtinct()).isFalse();
    }

    @Test
    void shouldValidateConstructorInputs() {
        LocalDateTime discovery = LocalDateTime.of(1900, 1, 1, 0, 0);
        LocalDateTime extinction = LocalDateTime.of(2030, 1, 1, 0, 0);

        assertThatThrownBy(() -> new Dinosaur(1L, null, "species", discovery, extinction, DinosaurStatus.ALIVE))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("name is required");

        assertThatThrownBy(() -> new Dinosaur(1L, "name", " ", discovery, extinction, DinosaurStatus.ALIVE))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("species is required");

        assertThatThrownBy(() -> new Dinosaur(1L, "name", "species", null, extinction, DinosaurStatus.ALIVE))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("discoveryDate is required");

        assertThatThrownBy(() -> new Dinosaur(1L, "name", "species", discovery, null, DinosaurStatus.ALIVE))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("extinctionDate is required");

        assertThatThrownBy(() -> new Dinosaur(1L, "name", "species", discovery, extinction, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("status is required");

        assertThatThrownBy(() -> new Dinosaur(
                1L,
                "name",
                "species",
                extinction,
                discovery,
                DinosaurStatus.ALIVE
        )).isInstanceOf(BusinessRuleException.class)
                .hasMessage("discoveryDate must be earlier than extinctionDate");
    }
}
