package com.school.sptech.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Nomes das filas
    public static final String CHAMPION_CREATED_QUEUE = "champion.created.queue";
    public static final String CHAMPION_UPDATED_QUEUE = "champion.updated.queue";
    public static final String CHAMPION_DELETED_QUEUE = "champion.deleted.queue";

    // Nome do exchange
    public static final String CHAMPION_EXCHANGE = "champion.exchange";

    // Routing keys
    public static final String CHAMPION_CREATED_ROUTING_KEY = "champion.created";
    public static final String CHAMPION_UPDATED_ROUTING_KEY = "champion.updated";
    public static final String CHAMPION_DELETED_ROUTING_KEY = "champion.deleted";

    // Exchange
    @Bean
    public TopicExchange championExchange() {
        return new TopicExchange(CHAMPION_EXCHANGE);
    }

    // Filas
    @Bean
    public Queue championCreatedQueue() {
        return QueueBuilder.durable(CHAMPION_CREATED_QUEUE).build();
    }

    @Bean
    public Queue championUpdatedQueue() {
        return QueueBuilder.durable(CHAMPION_UPDATED_QUEUE).build();
    }

    @Bean
    public Queue championDeletedQueue() {
        return QueueBuilder.durable(CHAMPION_DELETED_QUEUE).build();
    }

    // Bindings
    @Bean
    public Binding championCreatedBinding() {
        return BindingBuilder
                .bind(championCreatedQueue())
                .to(championExchange())
                .with(CHAMPION_CREATED_ROUTING_KEY);
    }

    @Bean
    public Binding championUpdatedBinding() {
        return BindingBuilder
                .bind(championUpdatedQueue())
                .to(championExchange())
                .with(CHAMPION_UPDATED_ROUTING_KEY);
    }

    @Bean
    public Binding championDeletedBinding() {
        return BindingBuilder
                .bind(championDeletedQueue())
                .to(championExchange())
                .with(CHAMPION_DELETED_ROUTING_KEY);
    }
}
