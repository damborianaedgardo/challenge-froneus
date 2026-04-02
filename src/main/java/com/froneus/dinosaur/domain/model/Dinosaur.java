package com.froneus.dinosaur.domain.model;

import com.froneus.dinosaur.domain.exception.BusinessRuleException;

import java.time.LocalDateTime;
import java.util.Objects;

public class Dinosaur {

    private final Long id;
    private String name;
    private String species;
    private LocalDateTime discoveryDate;
    private LocalDateTime extinctionDate;
    private DinosaurStatus status;

    public Dinosaur(Long id,
                    String name,
                    String species,
                    LocalDateTime discoveryDate,
                    LocalDateTime extinctionDate,
                    DinosaurStatus status) {
        this.id = id;
        this.name = normalize(name);
        this.species = normalize(species);
        this.discoveryDate = requireDate(discoveryDate, "discoveryDate is required");
        this.extinctionDate = requireDate(extinctionDate, "extinctionDate is required");
        this.status = Objects.requireNonNull(status, "status is required");
        validateTemporalRange(this.discoveryDate, this.extinctionDate);
        validateText(this.name, "name is required");
        validateText(this.species, "species is required");
    }

    public static Dinosaur newDinosaur(String name,
                                       String species,
                                       LocalDateTime discoveryDate,
                                       LocalDateTime extinctionDate) {
        return new Dinosaur(null, name, species, discoveryDate, extinctionDate, DinosaurStatus.ALIVE);
    }

    public void updateDetails(String name,
                              String species,
                              LocalDateTime discoveryDate,
                              LocalDateTime extinctionDate) {
        if (status == DinosaurStatus.EXTINCT) {
            throw new BusinessRuleException("An EXTINCT dinosaur cannot be modified");
        }

        String normalizedName = normalize(name);
        String normalizedSpecies = normalize(species);
        LocalDateTime normalizedDiscoveryDate = requireDate(discoveryDate, "discoveryDate is required");
        LocalDateTime normalizedExtinctionDate = requireDate(extinctionDate, "extinctionDate is required");

        validateText(normalizedName, "name is required");
        validateText(normalizedSpecies, "species is required");
        validateTemporalRange(normalizedDiscoveryDate, normalizedExtinctionDate);

        this.name = normalizedName;
        this.species = normalizedSpecies;
        this.discoveryDate = normalizedDiscoveryDate;
        this.extinctionDate = normalizedExtinctionDate;
    }

    public boolean markEndangered() {
        if (status == DinosaurStatus.ALIVE) {
            this.status = DinosaurStatus.ENDANGERED;
            return true;
        }
        return false;
    }

    public boolean markExtinct() {
        if (status != DinosaurStatus.EXTINCT) {
            this.status = DinosaurStatus.EXTINCT;
            return true;
        }
        return false;
    }

    private static void validateTemporalRange(LocalDateTime discoveryDate, LocalDateTime extinctionDate) {
        if (!discoveryDate.isBefore(extinctionDate)) {
            throw new BusinessRuleException("discoveryDate must be earlier than extinctionDate");
        }
    }

    private static void validateText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(message);
        }
    }

    private static LocalDateTime requireDate(LocalDateTime date, String message) {
        if (date == null) {
            throw new BusinessRuleException(message);
        }
        return date;
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public LocalDateTime getDiscoveryDate() {
        return discoveryDate;
    }

    public LocalDateTime getExtinctionDate() {
        return extinctionDate;
    }

    public DinosaurStatus getStatus() {
        return status;
    }
}
