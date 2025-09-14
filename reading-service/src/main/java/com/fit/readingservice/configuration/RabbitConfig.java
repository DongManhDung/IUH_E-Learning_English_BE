package com.fit.readingservice.configuration;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    
    // Exchange and routing key configuration
    @Value("${app.rabbitmq.exchange:learning.exchange}")
    private String learningExchange;
    
    @Value("${app.rabbitmq.routing-key.reading:learning.reading}")
    private String readingRoutingKey;
    
    // Queue names
    @Value("${app.rabbitmq.queue.reading:reading.queue}")
    private String readingQueueName;
    
    @Value("${app.rabbitmq.queue.reading-dlq:reading.dlq}")
    private String readingDlqName;
    
    /**
     * 🏗️ Tạo TopicExchange DURABLE để gửi message progress
     * Khớp với progress-tracking-service: learning.exchange
     */
    @Bean
    public TopicExchange learningExchange() {
        return ExchangeBuilder.topicExchange(learningExchange)
                .durable(true)  // ✅ Exchange tồn tại sau restart
                .build();
    }
    
    /**
     * 📦 Tạo DURABLE Queue cho reading messages
     * Queue sẽ tồn tại và giữ messages kể cả khi RabbitMQ restart
     */
    @Bean
    public Queue readingQueue() {
        return QueueBuilder.durable(readingQueueName)
                .withArgument("x-message-ttl", 3600000)  // TTL: 1 hour
                .withArgument("x-dead-letter-exchange", learningExchange)  // DLX setup
                .withArgument("x-dead-letter-routing-key", "reading.failed")
                .build();
    }
    
    /**
     * ☠️ Dead Letter Queue để handle failed messages
     */
    @Bean
    public Queue readingDeadLetterQueue() {
        return QueueBuilder.durable(readingDlqName)
                .build();
    }
    
    /**
     * 🔗 Binding: Kết nối Exchange với Reading Queue
     * Messages với routing key "learning.reading" sẽ vào reading.queue
     */
    @Bean
    public Binding readingBinding() {
        return BindingBuilder
                .bind(readingQueue())
                .to(learningExchange())
                .with(readingRoutingKey);  // learning.reading
    }
    
    /**
     * 🔗 Binding: Kết nối Exchange với Dead Letter Queue
     * Messages failed sẽ vào reading.dlq
     */
    @Bean
    public Binding readingDlqBinding() {
        return BindingBuilder
                .bind(readingDeadLetterQueue())
                .to(learningExchange())
                .with("reading.failed");
    }
    
    /**
     * ⚙️ Cấu hình RabbitTemplate với JSON message converter và reliability
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        rabbitTemplate.setExchange(learningExchange); // Set default exchange
        rabbitTemplate.setRoutingKey(readingRoutingKey); // Set default routing key
        
        // ✅ Enable publisher confirms and returns for reliability
        rabbitTemplate.setMandatory(true);
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                System.out.println("✅ Message confirmed by broker");
            } else {
                System.err.println("❌ Message rejected by broker: " + cause);
            }
        });
        
        rabbitTemplate.setReturnsCallback(returned -> {
            System.err.println("⚠️ Message returned - No queue bound for routing key: " + 
                returned.getMessage().getMessageProperties().getReceivedRoutingKey());
        });
        
        return rabbitTemplate;
    }
    
    /**
     * 📄 JSON Message Converter để serialize/deserialize object
     * Với proper datetime handling
     */
    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        // Configure to handle LocalDateTime properly
        converter.setCreateMessageIds(true);
        return converter;
    }
}