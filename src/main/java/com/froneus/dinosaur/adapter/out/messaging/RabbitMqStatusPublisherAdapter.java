package com.froneus.dinosaur.adapter.out.messaging;

import com.froneus.dinosaur.application.port.out.StatusChangePublisherPort;
import com.froneus.dinosaur.domain.model.DinosaurStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
public class RabbitMqStatusPublisherAdapter implements StatusChangePublisherPort {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public RabbitMqStatusPublisherAdapter(RabbitTemplate rabbitTemplate,
                                          @Value("${app.messaging.exchange}") String exchange,
                                          @Value("${app.messaging.routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Override
    public void publish(Long dinosaurId, DinosaurStatus newStatus, LocalDateTime timestamp) {
        rabbitTemplate.convertAndSend(exchange, routingKey, new StatusChangedMessage(dinosaurId, newStatus, timestamp));
        log.info("Status change event published. dinosaurId={} status={} routingKey={}", dinosaurId, newStatus, routingKey);
    }
}
