package com.froneus.dinosaur.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Challenge Froneus API")
                        .description("Documentacion de la API de gestion de dinosaurios")
                        .version("v1")
                        .contact(new Contact().name("Froneus")));
    }
}
