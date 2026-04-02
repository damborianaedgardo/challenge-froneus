package com.froneus.dinosaur.adapter.out.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfiguration {

    @Bean
    public TopicExchange dinosaurExchange(@Value("${app.messaging.exchange}") String exchange) {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    public Queue dinosaurStatusQueue(@Value("${app.messaging.queue}") String queue) {
        return new Queue(queue, true);
    }

    @Bean
    public Binding dinosaurStatusBinding(Queue dinosaurStatusQueue,
                                         TopicExchange dinosaurExchange,
                                         @Value("${app.messaging.routing-key}") String routingKey) {
        return BindingBuilder.bind(dinosaurStatusQueue).to(dinosaurExchange).with(routingKey);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
