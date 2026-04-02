package com.froneus.dinosaur;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class DinosaurApplicationTest {

    @Test
    void shouldInvokeSpringApplicationRunFromMain() {
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            String[] args = {"--server.port=0"};

            DinosaurApplication.main(args);

            springApplication.verify(() -> SpringApplication.run(DinosaurApplication.class, args));
        }
    }
}
