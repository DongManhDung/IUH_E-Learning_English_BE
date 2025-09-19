package com.fit.progresstrackingservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    // Tên exchange
    public static final String EXCHANGE = "learning.exchange";
    public static final String DLX_EXCHANGE = "learning.exchange"; // Dead Letter Exchange

    // Các queue cho từng kỹ năng
    public static final String LISTENING_QUEUE = "listening.queue";
    public static final String SPEAKING_QUEUE = "speaking.queue";
    public static final String READING_QUEUE = "reading.queue";
    public static final String WRITING_QUEUE = "writing.queue";
    public static final String PRACTICING_QUEUE = "practicing.queue";
    public static final String USER_QUEUE = "user.progress.queue";

    // Dead Letter Queues
    public static final String READING_DLQ = "reading.dlq";

    // Routing key
    public static final String LISTENING_ROUTING_KEY = "learning.listening";
    public static final String SPEAKING_ROUTING_KEY = "learning.speaking";
    public static final String READING_ROUTING_KEY = "learning.reading";
    public static final String WRITING_ROUTING_KEY = "learning.writing";
    public static final String PRACTICING_ROUTING_KEY = "learning.practicing";
    public static final String USER_ROUTING_KEY = "learning.user";

    // Exchange (topic để định tuyến theo routing key)
    @Bean
    public TopicExchange progressExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE)
                .durable(true)
                .build();
    }

    // Dead Letter Exchange (same as main exchange for simplicity)
    @Bean
    public TopicExchange deadLetterExchange() {
        return ExchangeBuilder.topicExchange(DLX_EXCHANGE)
                .durable(true)
                .build();
    }

    // Queue và binding cho từng service với cấu hình đầy đủ
    @Bean
    public Queue listeningQueue() {
        return QueueBuilder.durable(LISTENING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue speakingQueue() {
        return QueueBuilder.durable(SPEAKING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue readingQueue() {
        return QueueBuilder.durable(READING_QUEUE)
                .ttl(3600000) // TTL = 1h
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "reading.dead")
                .build();
    }

    @Bean
    public Queue writingQueue() {
        return QueueBuilder.durable(WRITING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue practicingQueue() {
        return QueueBuilder.durable(PRACTICING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue userProgressQueue() {
        return QueueBuilder.durable(USER_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .build();
    }

    // Dead Letter Queue for reading
    @Bean
    public Queue readingDeadLetterQueue() {
        return QueueBuilder.durable(READING_DLQ).build();
    }

    // Bindings cho main queues
    @Bean
    public Binding bindingListening(Queue listeningQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(listeningQueue).to(progressExchange).with(LISTENING_ROUTING_KEY);
    }

    @Bean
    public Binding bindingSpeaking(Queue speakingQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(speakingQueue).to(progressExchange).with(SPEAKING_ROUTING_KEY);
    }

    @Bean
    public Binding bindingReading(Queue readingQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(readingQueue).to(progressExchange).with(READING_ROUTING_KEY);
    }

    @Bean
    public Binding bindingWriting(Queue writingQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(writingQueue).to(progressExchange).with(WRITING_ROUTING_KEY);
    }

    @Bean
    public Binding bindingPracticing(Queue practicingQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(practicingQueue).to(progressExchange).with(PRACTICING_ROUTING_KEY);
    }

    @Bean
    public Binding bindingUserProgress(Queue userProgressQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(userProgressQueue).to(progressExchange).with(USER_ROUTING_KEY);
    }

    // Binding cho Dead Letter Queue
    @Bean
    public Binding bindingReadingDLQ(Queue readingDeadLetterQueue, TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(readingDeadLetterQueue).to(deadLetterExchange).with("reading.dead");
    }
    
    // Message converter for JSON serialization/deserialization
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    // RabbitTemplate for sending messages (if needed)
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
    
    // Container factory for @RabbitListener
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        return factory;
    }
}

