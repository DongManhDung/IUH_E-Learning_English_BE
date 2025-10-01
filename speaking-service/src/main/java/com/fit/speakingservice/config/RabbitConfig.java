package com.fit.speakingservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    
    // Exchange and Queue constants - aligned with progress-tracking-service
    public static final String LEARNING_EXCHANGE = "learning.exchange";
    public static final String SPEAKING_QUEUE = "speaking.queue";
    public static final String SPEAKING_ROUTING_KEY = "learning.speaking";
    public static final String DLX_EXCHANGE = "learning.exchange"; // Dead Letter Exchange
    
    // Exchange - shared with other services
    @Bean
    public TopicExchange learningExchange() {
        return ExchangeBuilder.topicExchange(LEARNING_EXCHANGE)
                .durable(true)
                .build();
    }
    
    // Main speaking queue with dead letter support
    @Bean
    public Queue speakingQueue() {
        return QueueBuilder.durable(SPEAKING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .build();
    }
    
    // Binding for speaking queue
    @Bean
    public Binding speakingBinding() {
        return BindingBuilder.bind(speakingQueue()).to(learningExchange()).with(SPEAKING_ROUTING_KEY);
    }
    
    // RabbitTemplate with JSON converter and LocalDateTime support
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        rabbitTemplate.setMandatory(true); // Ensure messages are delivered
        return rabbitTemplate;
    }
    
    // JSON Message Converter with proper LocalDateTime serialization
    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        // Configure to handle LocalDateTime properly
        converter.setCreateMessageIds(true);
        return converter;
    }
    
    // ObjectMapper bean for service injection with LocalDateTime support
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // Fix LocalDateTime array issue
        return mapper;
    }
}