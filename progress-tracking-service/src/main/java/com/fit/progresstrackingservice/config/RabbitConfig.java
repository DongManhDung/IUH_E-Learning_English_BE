package com.fit.progresstrackingservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình RabbitMQ tổng hợp cho progress-tracking-service
 * Định nghĩa các queue, exchange và binding để nhận message từ tất cả các service
 * Gộp cấu hình từ RabbitConfig và RabbitMQConfig để đồng bộ với toàn hệ thống
 */
@Configuration
public class RabbitConfig {
    
    // Tên exchange chính - sử dụng chuẩn từ RabbitMQConfig
    public static final String EXCHANGE = "learning.exchange";
    public static final String DLX_EXCHANGE = "learning.exchange"; // Dead Letter Exchange

    // Các queue cho từng kỹ năng - chuẩn hóa tên queue
    public static final String LISTENING_QUEUE = "listening.queue";
    public static final String SPEAKING_QUEUE = "speaking.queue";
    public static final String READING_QUEUE = "reading.queue";
    public static final String WRITING_QUEUE = "writing.queue";
    public static final String PRACTICING_QUEUE = "practicing.queue";
    public static final String USER_QUEUE = "user.progress.queue";

    // Dead Letter Queues để xử lý message lỗi
    public static final String READING_DLQ = "reading.dlq";

    // Routing key - chuẩn hóa routing key cho toàn hệ thống
    public static final String LISTENING_ROUTING_KEY = "learning.listening";
    public static final String SPEAKING_ROUTING_KEY = "learning.speaking";
    public static final String READING_ROUTING_KEY = "learning.reading";
    public static final String WRITING_ROUTING_KEY = "learning.writing";
    public static final String PRACTICING_ROUTING_KEY = "learning.practicing";
    public static final String USER_ROUTING_KEY = "learning.user";
    
    // Exchange chính (topic để định tuyến theo routing key)
    @Bean
    public TopicExchange progressExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE)
                .durable(true) // Exchange bền vững, không mất khi restart
                .build();
    }

    // Dead Letter Exchange (cùng exchange chính để đơn giản)
    @Bean
    public TopicExchange deadLetterExchange() {
        return ExchangeBuilder.topicExchange(DLX_EXCHANGE)
                .durable(true)
                .build();
    }

    // Queue nhận message từ listening-service
    @Bean
    public Queue listeningQueue() {
        return QueueBuilder.durable(LISTENING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-message-ttl", 3600000) // TTL 1 giờ
                .withArgument("x-max-length", 1000) // Tối đa 1000 messages
                .build();
    }

    // Queue nhận message từ speaking-service
    @Bean
    public Queue speakingQueue() {
        return QueueBuilder.durable(SPEAKING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-message-ttl", 3600000)
                .withArgument("x-max-length", 1000)
                .build();
    }

    // Queue nhận message từ reading-service với cấu hình đặc biệt
    @Bean
    public Queue readingQueue() {
        return QueueBuilder.durable(READING_QUEUE)
                .ttl(3600000) // TTL = 1h cho reading messages
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "reading.dead")
                .withArgument("x-max-length", 1000)
                .build();
    }

    // Queue nhận message từ writing-service
    @Bean
    public Queue writingQueue() {
        return QueueBuilder.durable(WRITING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-message-ttl", 3600000)
                .withArgument("x-max-length", 1000)
                .build();
    }

    // Queue nhận message từ practicing-service
    @Bean
    public Queue practicingQueue() {
        return QueueBuilder.durable(PRACTICING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-message-ttl", 3600000)
                .withArgument("x-max-length", 1000)
                .build();
    }

    // Queue nhận message từ user-service (nếu có)
    @Bean
    public Queue userProgressQueue() {
        return QueueBuilder.durable(USER_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-message-ttl", 3600000)
                .withArgument("x-max-length", 500)
                .build();
    }

    // Dead Letter Queue cho reading messages lỗi
    @Bean
    public Queue readingDeadLetterQueue() {
        return QueueBuilder.durable(READING_DLQ).build();
    }

    // Binding listening queue với exchange
    @Bean
    public Binding bindingListening(Queue listeningQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(listeningQueue).to(progressExchange).with(LISTENING_ROUTING_KEY);
    }

    // Binding speaking queue với exchange
    @Bean
    public Binding bindingSpeaking(Queue speakingQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(speakingQueue).to(progressExchange).with(SPEAKING_ROUTING_KEY);
    }

    // Binding reading queue với exchange
    @Bean
    public Binding bindingReading(Queue readingQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(readingQueue).to(progressExchange).with(READING_ROUTING_KEY);
    }

    // Binding writing queue với exchange
    @Bean
    public Binding bindingWriting(Queue writingQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(writingQueue).to(progressExchange).with(WRITING_ROUTING_KEY);
    }

    // Binding practicing queue với exchange
    @Bean
    public Binding bindingPracticing(Queue practicingQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(practicingQueue).to(progressExchange).with(PRACTICING_ROUTING_KEY);
    }

    // Binding user progress queue với exchange
    @Bean
    public Binding bindingUserProgress(Queue userProgressQueue, TopicExchange progressExchange) {
        return BindingBuilder.bind(userProgressQueue).to(progressExchange).with(USER_ROUTING_KEY);
    }

    // Binding Dead Letter Queue cho reading
    @Bean
    public Binding bindingReadingDLQ(Queue readingDeadLetterQueue, TopicExchange deadLetterExchange) {
        return BindingBuilder.bind(readingDeadLetterQueue).to(deadLetterExchange).with("reading.dead");
    }
    
    // Message converter cho JSON serialization/deserialization
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    // RabbitTemplate để gửi messages (nếu cần)
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        // Cấu hình retry và timeout
        rabbitTemplate.setMandatory(true); // Đảm bảo message được deliver
        return rabbitTemplate;
    }
    
    // Container factory cho @RabbitListener với cấu hình tối ưu
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        
        // Cấu hình performance và error handling
        factory.setConcurrentConsumers(3); // Số consumer đồng thời
        factory.setMaxConcurrentConsumers(10); // Số consumer tối đa
        factory.setPrefetchCount(10); // Prefetch để tối ưu throughput
        factory.setDefaultRequeueRejected(false); // Không requeue message lỗi
        
        return factory;
    }
}
    
    // Các queue để nhận progress từ các service
    public static final String SPEAKING_PROGRESS_QUEUE = "speaking.progress.queue";
    public static final String READING_PROGRESS_QUEUE = "reading.progress.queue";
    public static final String LISTENING_PROGRESS_QUEUE = "listening.progress.queue";
    public static final String WRITING_PROGRESS_QUEUE = "writing.progress.queue";
    public static final String PRACTICING_PROGRESS_QUEUE = "practicing.progress.queue";
    
    // Các routing key để nhận message từ services
    public static final String SPEAKING_ROUTING_KEY = "speaking.progress";
    public static final String READING_ROUTING_KEY = "reading.progress";
    public static final String LISTENING_ROUTING_KEY = "listening.progress";
    public static final String WRITING_ROUTING_KEY = "writing.progress";
    public static final String PRACTICING_ROUTING_KEY = "practicing.progress";
    
    // Tạo topic exchange để route message dựa trên routing key
    @Bean
    public TopicExchange learningExchange() {
        return new TopicExchange(LEARNING_EXCHANGE);
    }
    
    // Queue nhận message từ speaking-service
    @Bean
    public Queue speakingProgressQueue() {
        return QueueBuilder.durable(SPEAKING_PROGRESS_QUEUE)
            .withArgument("x-message-ttl", 300000) // Message TTL 5 phút
            .withArgument("x-max-length", 1000) // Tối đa 1000 message
            .build();
    }
    
    // Queue nhận message từ reading-service
    @Bean
    public Queue readingProgressQueue() {
        return QueueBuilder.durable(READING_PROGRESS_QUEUE)
            .withArgument("x-message-ttl", 300000)
            .withArgument("x-max-length", 1000)
            .build();
    }
    
    // Queue nhận message từ listening-service
    @Bean
    public Queue listeningProgressQueue() {
        return QueueBuilder.durable(LISTENING_PROGRESS_QUEUE)
            .withArgument("x-message-ttl", 300000)
            .withArgument("x-max-length", 1000)
            .build();
    }
    
    // Queue nhận message từ writing-service
    @Bean
    public Queue writingProgressQueue() {
        return QueueBuilder.durable(WRITING_PROGRESS_QUEUE)
            .withArgument("x-message-ttl", 300000)
            .withArgument("x-max-length", 1000)
            .build();
    }
    
    // Queue nhận message từ practicing-service
    @Bean
    public Queue practicingProgressQueue() {
        return QueueBuilder.durable(PRACTICING_PROGRESS_QUEUE)
            .withArgument("x-message-ttl", 300000)
            .withArgument("x-max-length", 1000)
            .build();
    }
    
    // Binding speaking queue với exchange
    @Bean
    public Binding speakingProgressBinding() {
        return BindingBuilder.bind(speakingProgressQueue())
            .to(learningExchange())
            .with(SPEAKING_ROUTING_KEY);
    }
    
    // Binding reading queue với exchange
    @Bean
    public Binding readingProgressBinding() {
        return BindingBuilder.bind(readingProgressQueue())
            .to(learningExchange())
            .with(READING_ROUTING_KEY);
    }
    
    // Binding listening queue với exchange
    @Bean
    public Binding listeningProgressBinding() {
        return BindingBuilder.bind(listeningProgressQueue())
            .to(learningExchange())
            .with(LISTENING_ROUTING_KEY);
    }
    
    // Binding writing queue với exchange
    @Bean
    public Binding writingProgressBinding() {
        return BindingBuilder.bind(writingProgressQueue())
            .to(learningExchange())
            .with(WRITING_ROUTING_KEY);
    }
    
    // Binding practicing queue với exchange
    @Bean
    public Binding practicingProgressBinding() {
        return BindingBuilder.bind(practicingProgressQueue())
            .to(learningExchange())
            .with(PRACTICING_ROUTING_KEY);
    }
    
    // Cấu hình JSON converter để serialize/deserialize message
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    // Cấu hình RabbitTemplate với JSON converter
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
    
    // Cấu hình listener container factory với JSON converter
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        factory.setConcurrentConsumers(3); // Số consumer đồng thời
        factory.setMaxConcurrentConsumers(10); // Số consumer tối đa
        factory.setPrefetchCount(10); // Prefetch count để tối ưu performance
        return factory;
    }
}