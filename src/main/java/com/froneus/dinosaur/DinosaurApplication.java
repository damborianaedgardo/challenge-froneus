package com.froneus.dinosaur;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DinosaurApplication {

    public static void main(String[] args) {
        SpringApplication.run(DinosaurApplication.class, args);
    }
}
