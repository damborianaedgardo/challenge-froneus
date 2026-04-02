package com.froneus.dinosaur.domain.exception;

public class DinosaurNotFoundException extends RuntimeException {

    public DinosaurNotFoundException(Long dinosaurId) {
        super("Dinosaur with id %d was not found".formatted(dinosaurId));
    }
}
