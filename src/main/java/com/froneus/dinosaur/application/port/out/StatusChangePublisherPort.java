package com.froneus.dinosaur.application.port.out;

import com.froneus.dinosaur.domain.model.DinosaurStatus;

import java.time.LocalDateTime;

public interface StatusChangePublisherPort {
    void publish(Long dinosaurId, DinosaurStatus newStatus, LocalDateTime timestamp);
}
