package com.froneus.dinosaur.application.port.in;

import com.froneus.dinosaur.application.command.CreateDinosaurCommand;
import com.froneus.dinosaur.domain.model.Dinosaur;

public interface CreateDinosaurUseCase {
    Dinosaur create(CreateDinosaurCommand command);
}
