package com.froneus.dinosaur.application.port.in;

import com.froneus.dinosaur.application.command.UpdateDinosaurCommand;
import com.froneus.dinosaur.domain.model.Dinosaur;

public interface UpdateDinosaurUseCase {
    Dinosaur update(Long dinosaurId, UpdateDinosaurCommand command);
}
