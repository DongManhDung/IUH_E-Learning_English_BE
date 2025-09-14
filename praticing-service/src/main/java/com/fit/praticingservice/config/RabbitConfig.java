package com.fit.praticingservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    
    // Exchange and Queue constants
    public static final String LEARNING_EXCHANGE = "learning.exchange";
    public static final String PRACTICING_QUEUE = "practicing.queue";
    public static final String PRACTICING_ROUTING_KEY = "learning.practicing";
    public static final String DLX_EXCHANGE = "learning.exchange"; // Same as main exchange for consistency
    
    // Exchange - shared with other services
    @Bean
    public TopicExchange learningExchange() {
        return new TopicExchange(LEARNING_EXCHANGE, true, false);
    }
    
    // Main practicing queue with dead letter support
    @Bean
    public Queue practicingQueue() {
        return QueueBuilder.durable(PRACTICING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .build();
    }
    
    // Binding for main queue
    @Bean
    public Binding practicingBinding() {
        return BindingBuilder.bind(practicingQueue()).to(learningExchange()).with(PRACTICING_ROUTING_KEY);
    }
    
    // Message converter with LocalDateTime support
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        // Configure to handle LocalDateTime properly
        converter.setCreateMessageIds(true);
        return converter;
    }



    // RabbitTemplate with JSON converter
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        rabbitTemplate.setMandatory(true); // Ensure messages are delivered
        return rabbitTemplate;
    }
    
    // ObjectMapper bean for service injection
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }
}