package com.fit.readingservice.service;

import com.fit.readingservice.dto.ReadingProgressDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProducer {
    
    private final RabbitTemplate rabbitTemplate;
    
    // Sử dụng cùng config với progress-tracking-service
    @Value("${app.rabbitmq.exchange:learning.exchange}")
    private String learningExchange;
    
    @Value("${app.rabbitmq.routing-key.reading:learning.reading}")
    private String readingRoutingKey;
    
    /**
     * Gửi thông tin tiến độ reading đến progress-tracking-service
     */
    public void sendReadingProgress(ReadingProgressDto progressData) {
        try {
            log.info("🚀 Sending reading progress for user: {} testId: {} sectionId: {} itemId: {} questionId: {}", 
                progressData.getUserId(), progressData.getTestId(), progressData.getSectionId(), 
                progressData.getItemId(), progressData.getQuestionId());
            
            // ✅ Log detailed message content
            log.debug("📋 Message content details:");
            log.debug("   - userId: {}", progressData.getUserId());
            log.debug("   - testId: {}", progressData.getTestId()); 
            log.debug("   - sectionId: {}", progressData.getSectionId());
            log.debug("   - itemId: {}", progressData.getItemId());
            log.debug("   - questionId: {}", progressData.getQuestionId());
            log.debug("   - sectionType: {}", progressData.getSectionType());
            log.debug("   - startTime: {}", progressData.getStartTime());
            log.debug("   - endTime: {}", progressData.getEndTime());
            log.debug("   - totalQuestions: {}", progressData.getTotalQuestions());
            log.debug("   - correctAnswers: {}", progressData.getCorrectAnswers());
            log.debug("   - accuracy: {}%", progressData.getAccuracy());
            log.debug("   - completionPercentage: {}%", progressData.getCompletionPercentage());
            log.debug("   - timeSpentSeconds: {}s", progressData.getTimeSpentSeconds());
            log.debug("   - isCompleted: {}", progressData.getIsCompleted());
            log.debug("   - difficulty: {}", progressData.getDifficulty());
            log.debug("   - answers count: {}", progressData.getAnswers() != null ? progressData.getAnswers().size() : 0);
            
            // ✅ Log message as JSON for debugging
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
                String jsonMessage = mapper.writeValueAsString(progressData);
                log.info("📨 RabbitMQ Message JSON: {}", jsonMessage);
            } catch (Exception jsonEx) {
                log.warn("⚠️ Could not serialize message to JSON for logging: {}", jsonEx.getMessage());
            }
            
            // Gửi đến learning.exchange với routing key learning.reading
            rabbitTemplate.convertAndSend(learningExchange, readingRoutingKey, progressData);
            
            log.info("✅ Reading progress sent successfully to exchange: {} with routing key: {}", 
                learningExchange, readingRoutingKey);
                
        } catch (org.springframework.amqp.AmqpTimeoutException e) {
            log.error("⏱️ RabbitMQ Connection Timeout! RabbitMQ server may be overloaded or unreachable.");
            log.error("   Error: {}", e.getMessage());
            log.error("   💡 Suggestions:");
            log.error("   1. Check if RabbitMQ is running: docker ps | grep rabbitmq");
            log.error("   2. Restart RabbitMQ: docker-compose restart rabbitmq");
            log.error("   3. Check RabbitMQ logs: docker-compose logs rabbitmq");
            log.error("   4. Verify network connectivity to RabbitMQ");
            // ❌ KHÔNG throw exception để tránh crash app
            log.warn("⚠️ Message sending failed but continuing application execution...");
            
        } catch (org.springframework.amqp.AmqpAuthenticationException e) {
            log.error("🔐 RabbitMQ Authentication Failed! Check username/password in application.yml");
            log.error("Current config: host=localhost, port=5672, username=admin, password=admin");
            log.error("Make sure RabbitMQ is running with: docker-compose up -d rabbitmq");
            log.warn("⚠️ Authentication failed but continuing application execution...");
            
        } catch (org.springframework.amqp.AmqpConnectException e) {
            log.error("🔌 Cannot connect to RabbitMQ! Is RabbitMQ running?");
            log.error("Try: docker-compose up -d rabbitmq");
            log.error("Connection error: {}", e.getMessage());
            log.warn("⚠️ Connection failed but continuing application execution...");
            
        } catch (Exception e) {
            log.error("❌ Unexpected error sending reading progress for user: {} testId: {} sectionId: {}", 
                progressData.getUserId(), progressData.getTestId(), progressData.getSectionId());
            log.error("Error type: {} - Message: {}", e.getClass().getSimpleName(), e.getMessage());
            log.warn("⚠️ Message sending failed but continuing application execution...");
        }
    }
    
    /**
     * Gửi thông báo bắt đầu section với itemId
     */
    public void sendSectionStarted(Long userId, Long sectionId, Long itemId, String sectionTitle, String sectionType)
    {
        try {
            log.info("🚀 Sending section STARTED for user: {} section: {} item: {} title: {}", 
                userId, sectionId, itemId, sectionTitle);

            // Tạo progress data cho section started với itemId
            ReadingProgressDto progressData = ReadingProgressDto.builder()
                    .userId(userId)
                    .sectionId(sectionId)
                    .itemId(itemId) // ✅ Thêm itemId
                    .questionId(null) // ✅ Section started chưa có questionId cụ thể
                    .testId(1L)
                    .sectionType(sectionType)
                    .startTime(LocalDateTime.now())
                    .isCompleted(false)
                    .completionPercentage(0)
                    .timeSpentSeconds(0L)
                    .totalQuestions(0)
                    .correctAnswers(0)
                    .accuracy(0.0)
                    .difficulty("unknown")
                    // ✅ Set additional fields for full compatibility
                    .timeSpent(0L)
                    .status("STARTED")
                    .completedAt(null)
                    .build();
            
            // ✅ Log message content trước khi gửi
            log.info("📨 Section STARTED message content: userId={}, sectionId={}, itemId={}, questionId={}, sectionType={}", 
                progressData.getUserId(), progressData.getSectionId(), progressData.getItemId(), 
                progressData.getQuestionId(), progressData.getSectionType());
                    
            // ✅ Sử dụng lại method sendReadingProgress thay vì duplicate code
            sendReadingProgress(progressData);
            
            log.info("✅ Section STARTED message sent successfully");
            
        } catch (Exception e) {
            log.error("❌ Failed to send section started message: {}", e.getMessage(), e);
            log.warn("⚠️ Section started message failed but section will still be started for user...");
            // ❌ KHÔNG throw exception để tránh crash app
        }
    }
    
    /**
     * Backward compatibility - method cũ không có itemId
     */
    public void sendSectionStarted(Long userId, Long sectionId, String sectionTitle, String sectionType) {
        sendSectionStarted(userId, sectionId, null, sectionTitle, sectionType);
    }
    
    /**
     * Gửi thông báo bắt đầu section với questionId cụ thể
     */
    public void sendSectionStartedWithQuestion(Long userId, Long sectionId, Long itemId, Long questionId,
                                               String sectionTitle, String sectionType) {
        try {
            log.info("🚀 Sending section STARTED for user: {} section: {} item: {} question: {} title: {}", 
                userId, sectionId, itemId, questionId, sectionTitle);

            // Tạo progress data cho section started với questionId
            ReadingProgressDto progressData = ReadingProgressDto.builder()
                    .userId(userId)
                    .sectionId(sectionId)
                    .itemId(itemId)
                    .questionId(questionId) // ✅ Thêm questionId cụ thể
                    .testId(1L)
                    .sectionType(sectionType)
                    .startTime(LocalDateTime.now())
                    .isCompleted(false)
                    .completionPercentage(0)
                    .timeSpentSeconds(0L)
                    .totalQuestions(0)
                    .correctAnswers(0)
                    .accuracy(0.0)
                    .difficulty("unknown")
                    // ✅ Set additional fields for full compatibility
                    .timeSpent(0L)
                    .status("STARTED")
                    .completedAt(null)
                    .build();
            
            // ✅ Log message content trước khi gửi
            log.info("📨 Section STARTED WITH QUESTION message content: userId={}, sectionId={}, itemId={}, questionId={}, sectionType={}", 
                progressData.getUserId(), progressData.getSectionId(), progressData.getItemId(), 
                progressData.getQuestionId(), progressData.getSectionType());
                    
            // Gửi progress data
            sendReadingProgress(progressData);
            
            log.info("✅ Section STARTED message sent successfully with questionId: {}", questionId);
            
        } catch (Exception e) {
            log.error("❌ Failed to send section started with question message: {}", e.getMessage(), e);
            log.warn("⚠️ Section started with question message failed but section will still be started for user...");
            // ❌ KHÔNG throw exception để tránh crash app
        }
    }
    
    /**
     * Gửi thông báo hoàn thành section với progress data đầy đủ
     */
    public void sendSectionCompleted(ReadingProgressDto progressData) {
        try {
            log.info("🎯 Sending section COMPLETED for user: {} section: {} item: {} questionId: {} score: {}", 
                progressData.getUserId(), progressData.getSectionId(), progressData.getItemId(), 
                progressData.getQuestionId());

            // Đảm bảo message có đầy đủ thông tin completed
            if (progressData.getEndTime() == null) {
                progressData.setEndTime(LocalDateTime.now());
            }
            if (progressData.getIsCompleted() == null) {
                progressData.setIsCompleted(true);
            }
            if (progressData.getCompletionPercentage() == null) {
                progressData.setCompletionPercentage(100);
            }
            
            // ✅ Set additional completion fields
            progressData.setStatus("COMPLETED");
            progressData.setCompletedAt(progressData.getEndTime());
            progressData.setTimeSpent(progressData.getTimeSpentSeconds());
            
            // ✅ Log message content trước khi gửi
            log.info("📨 Section COMPLETED message content: userId={}, sectionId={}, itemId={}, questionId={}, accuracy={}%, totalQuestions={}, correctAnswers={}", 
                progressData.getUserId(), progressData.getSectionId(), progressData.getItemId(), 
                progressData.getQuestionId(), progressData.getAccuracy(), progressData.getTotalQuestions(), 
                progressData.getCorrectAnswers());
            
            // Gửi progress data đầy đủ
            sendReadingProgress(progressData);
            
            log.info("✅ Section COMPLETED message sent successfully with questionId: {}", 
                progressData.getQuestionId());
            
        } catch (Exception e) {
            log.error("❌ Failed to send section completed message: {}", e.getMessage(), e);
            log.warn("⚠️ Section completed message failed but result will still be returned to user...");
            // ❌ KHÔNG throw exception để tránh crash app
        }
    }
}