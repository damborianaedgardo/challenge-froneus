package com.froneus.dinosaur.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.froneus.dinosaur.adapter.out.messaging.StatusChangedMessage;
import com.froneus.dinosaur.adapter.out.persistence.SpringDataDinosaurRepository;
import com.froneus.dinosaur.application.port.in.RefreshDinosaurStatusesUseCase;
import com.froneus.dinosaur.domain.model.DinosaurStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class DinosaurEndpointIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRESQL = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("dinosaurdb")
            .withUsername("postgres")
            .withPassword("postgres");

    @Container
    static final RabbitMQContainer RABBITMQ = new RabbitMQContainer("rabbitmq:3.13-management-alpine");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRESQL::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRESQL::getUsername);
        registry.add("spring.datasource.password", POSTGRESQL::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.rabbitmq.host", RABBITMQ::getHost);
        registry.add("spring.rabbitmq.port", RABBITMQ::getAmqpPort);
        registry.add("spring.rabbitmq.username", () -> "guest");
        registry.add("spring.rabbitmq.password", () -> "guest");
        registry.add("app.scheduler.enabled", () -> "false");
        registry.add("app.messaging.exchange", () -> "test.dinosaur.status.exchange");
        registry.add("app.messaging.queue", () -> "test.dinosaur.status.queue");
        registry.add("app.messaging.routing-key", () -> "test.dinosaur.status.changed");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SpringDataDinosaurRepository repository;

    @Autowired
    private RefreshDinosaurStatusesUseCase refreshDinosaurStatusesUseCase;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${app.messaging.queue}")
    private String queueName;

    @BeforeEach
    void cleanState() {
        repository.deleteAll();
        rabbitTemplate.execute(channel -> {
            channel.queuePurge(queueName);
            return null;
        });
    }

    @Test
    void shouldExecuteCrudThroughEndpointsWithRealDatabase() throws Exception {
        String createPayload = """
                {
                  "name": "Aucasaurus",
                  "species": "Abelisaurid",
                  "discoveryDate": "1999-01-01T00:00:00",
                  "extinctionDate": "2035-01-01T00:00:00",
                  "status": "ALIVE"
                }
                """;

        String createBody = mockMvc.perform(post("/dinosaur")
                        .contentType(APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Aucasaurus"))
                .andExpect(jsonPath("$.status").value("ALIVE"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long dinosaurId = objectMapper.readTree(createBody).get("id").asLong();

        mockMvc.perform(get("/dinosaur/{id}", dinosaurId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dinosaurId))
                .andExpect(jsonPath("$.species").value("Abelisaurid"));

        String updatePayload = """
                {
                  "name": "Aucasaurus Prime",
                  "species": "Abelisaurid",
                  "discoveryDate": "2000-01-01T00:00:00",
                  "extinctionDate": "2036-01-01T00:00:00"
                }
                """;

        mockMvc.perform(put("/dinosaur/{id}", dinosaurId)
                        .contentType(APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aucasaurus Prime"));

        mockMvc.perform(get("/dinosaur"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(delete("/dinosaur/{id}", dinosaurId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/dinosaur/{id}", dinosaurId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldPublishToRabbitMqWhenStatusChangesAfterEndpointCreate() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        String createPayload = """
                {
                  "name": "%s",
                  "species": "Carcharodontosauridae",
                  "discoveryDate": "%s",
                  "extinctionDate": "%s",
                  "status": "ALIVE"
                }
                """.formatted(
                "Giganotosaurus",
                now.minusDays(2),
                now.plusHours(2)
        );

        String createBody = mockMvc.perform(post("/dinosaur")
                        .contentType(APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long dinosaurId = objectMapper.readTree(createBody).get("id").asLong();

        int updated = refreshDinosaurStatusesUseCase.refreshStatuses();
        assertThat(updated).isEqualTo(1);

        StatusChangedMessage message = (StatusChangedMessage) rabbitTemplate.receiveAndConvert(queueName, 5_000);

        assertThat(message).isNotNull();
        assertThat(message.dinosaurId()).isEqualTo(dinosaurId);
        assertThat(message.newStatus()).isEqualTo(DinosaurStatus.ENDANGERED);

        assertThat(repository.findById(dinosaurId).orElseThrow().getStatus())
                .isEqualTo(DinosaurStatus.ENDANGERED);
    }
}
