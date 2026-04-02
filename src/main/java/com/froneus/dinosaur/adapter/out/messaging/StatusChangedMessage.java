package com.froneus.dinosaur.adapter.out.messaging;

import com.froneus.dinosaur.domain.model.DinosaurStatus;

import java.time.LocalDateTime;

public record StatusChangedMessage(
        Long dinosaurId,
        DinosaurStatus newStatus,
        LocalDateTime timestamp
) {
}
