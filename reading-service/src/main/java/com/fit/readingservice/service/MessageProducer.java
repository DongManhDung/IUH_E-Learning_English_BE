package com.fit.readingservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fit.readingservice.dto.ReadingProgressDto;
import com.fit.readingservice.dto.ReadingProgressToeicDTO;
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

    public void sendReadingProgressToeic(ReadingProgressToeicDTO progressToeicDTO){
        try{
            ObjectMapper mapper=new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            String jsonprogressMessage= mapper.writeValueAsString(progressToeicDTO);
        }catch (Exception jsonEx) {
            log.warn("Could not serialize message to JSON for logging: {}", jsonEx.getMessage());
        }

        // Gửi đến learning.exchange với routing key learning.reading
        rabbitTemplate.convertAndSend(learningExchange, readingRoutingKey, progressToeicDTO);
    }
    /**
     * Gửi thông tin tiến độ reading đến progress-tracking-service
     */
    public void sendReadingProgress(ReadingProgressDto progressData) {
        try {

            // Log message as JSON for debugging
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
                String jsonMessage = mapper.writeValueAsString(progressData);

            } catch (Exception jsonEx) {
                log.warn("Could not serialize message to JSON for logging: {}", jsonEx.getMessage());
            }
            
            // Gửi đến learning.exchange với routing key learning.reading
            rabbitTemplate.convertAndSend(learningExchange, readingRoutingKey, progressData);

                
        } catch (org.springframework.amqp.AmqpTimeoutException e) {

            log.warn(" Message sending failed but continuing application execution...");
            
        } catch (org.springframework.amqp.AmqpAuthenticationException e) {

            log.warn(" Authentication failed but continuing application execution...");
            
        } catch (org.springframework.amqp.AmqpConnectException e) {

            log.error("Connection error: {}", e.getMessage());

            
        } catch (Exception e) {

            log.warn(" Message sending failed but continuing application execution...");
        }
    }
    
    /**
     * Gửi thông báo bắt đầu section với itemId
     */
    public void sendSectionStarted(String userId, Long sectionId, Long itemId, String sectionTitle, String sectionType)
    {
        try {
            log.info("🚀 Sending section STARTED for user: {} section: {} item: {} title: {}", 
                userId, sectionId, itemId, sectionTitle);

            // Tạo progress data cho section started với itemId
            ReadingProgressDto progressData = ReadingProgressDto.builder()
                    .userId(userId)
                    .sectionId(sectionId)
                    .itemId(itemId) //  Thêm itemId
                    .questionId(null) //  Section started chưa có questionId cụ thể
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

                    .timeSpent(0L)
                    .status("STARTED")
                    .completedAt(null)
                    .build();
            
            //  Log message content trước khi gửi

                    
            //  Sử dụng lại method sendReadingProgress thay vì duplicate code
            sendReadingProgress(progressData);

            
        } catch (Exception e) {
            log.error(" Failed to send section started message: {}", e.getMessage(), e);

        }
    }
    
    /**
     * Backward compatibility - method cũ không có itemId
     */
    public void sendSectionStarted(String userId, Long sectionId, String sectionTitle, String sectionType) {
        sendSectionStarted(userId, sectionId, null, sectionTitle, sectionType);
    }
    
    /**
     * Gửi thông báo bắt đầu section với questionId cụ thể
     */
    public void sendSectionStartedWithQuestion(String userId, Long sectionId, Long itemId, Long questionId,
                                               String sectionTitle, String sectionType) {
        try {

            // Tạo progress data cho section started với questionId
            ReadingProgressDto progressData = ReadingProgressDto.builder()
                    .userId(userId)
                    .sectionId(sectionId)
                    .itemId(itemId)
                    .questionId(questionId) //  Thêm questionId cụ thể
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
                    //  Set additional fields for full compatibility
                    .timeSpent(0L)
                    .status("STARTED")
                    .completedAt(null)
                    .build();
            

                    
            // Gửi progress data
            sendReadingProgress(progressData);
            
            log.info(" Section STARTED message sent successfully with questionId: {}", questionId);
            
        } catch (Exception e) {
            log.error(" Failed to send section started with question message: {}", e.getMessage(), e);

        }
    }
    
    /**
     * Gửi thông báo hoàn thành section với progress data đầy đủ
     */
    public void sendSectionCompleted(ReadingProgressDto progressData) {
        try {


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
            
            //  Set additional completion fields
            progressData.setStatus("COMPLETED");
            progressData.setCompletedAt(progressData.getEndTime());
            progressData.setTimeSpent(progressData.getTimeSpentSeconds());
            
            //  Log message content trước khi gửi

            // Gửi progress data đầy đủ
            sendReadingProgress(progressData);
            
            log.info(" Section COMPLETED message sent successfully with questionId: {}",
                progressData.getQuestionId());
            
        } catch (Exception e) {
            log.error(" Failed to send section completed message: {}", e.getMessage(), e);

        }
    }
}