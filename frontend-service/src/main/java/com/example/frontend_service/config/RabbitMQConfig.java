package com.example.frontend_service.config;


import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    @Bean
    public Queue productQueue() {
        return new Queue("product.created.queue", true);
    }

    @Bean
    public DirectExchange productExchange() {
        return new DirectExchange("product.exchange");
    }

    @Bean
    public Binding productBinding(
            Queue productQueue,
            DirectExchange productExchange
    ) {
        return BindingBuilder
                .bind(productQueue)
                .to(productExchange)
                .with("product.created");
    }
}
