package com.fit.writingservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.writingservice.config.RabbitConfig;
import com.fit.writingservice.dto.WritingProgressDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProducer {
    
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    
    /**
     * Gửi thông tin tiến độ writing đến progress-tracking-service
     */
    public void sendWritingProgress(WritingProgressDto progressData) {
        try {

            // Log detailed JSON message for debugging
            String jsonMessage = objectMapper.writeValueAsString(progressData);
            log.debug(" Writing progress JSON message: {}", jsonMessage);
            
            rabbitTemplate.convertAndSend(
                RabbitConfig.LEARNING_EXCHANGE, 
                RabbitConfig.WRITING_ROUTING_KEY, 
                progressData
            );
            
            log.info(" Writing progress sent successfully to exchange: {} with routing key: {}",
                RabbitConfig.LEARNING_EXCHANGE, RabbitConfig.WRITING_ROUTING_KEY);
                
        } catch (JsonProcessingException e) {
            log.error(" Failed to serialize writing progress message", e);
        } catch (Exception e) {
            log.error(" Failed to send writing progress for user: {} writingId: {} - Error: {}",
                progressData.getUserId(), progressData.getWritingId(), e.getMessage(), e);
        }
    }
    
    /**
     * Gửi thông báo bắt đầu writing
     */
    public void sendWritingStarted(String userId, Long writingId) {
        WritingProgressDto progressData = new WritingProgressDto(userId, writingId);
                

        sendWritingProgress(progressData);
    }
    /**
     * Gửi thông báo cập nhật tiến độ writing (khi user đang viết)
     */
    public void sendProgressUpdate(String userId, Long writingId, String content, Long timeSpentSeconds) {
        WritingProgressDto progressData = WritingProgressDto.builder()
                .userId(userId)
                .writingId(writingId)
                .userContent(content)
                .timeSpentSeconds(timeSpentSeconds)
                .status("IN_PROGRESS")
                .build();

        sendWritingProgress(progressData);
    }
    
    /**
     * Gửi thông báo submit bài viết
     */
    public WritingProgressDto sendWritingSubmitted(String userId, Long writingId, String content) {
        WritingProgressDto progressData = WritingProgressDto.builder()
                .userId(userId)
                .writingId(writingId)
                .userContent(content)
                .status("SUBMITTED")
                .endTime(java.time.LocalDateTime.now())
                .build();

        sendWritingProgress(progressData);
        return progressData;
    }
    
    /**
     * Gửi thông báo kết quả đánh giá
     */
    public void sendWritingEvaluated(String userId, Long writingId, Double totalScore, Long grammaticalAccuracy,
                                   String rewrittenContent, String strengths, String weaknesses, String commentEval) {
        WritingProgressDto progressData = WritingProgressDto.builder()
                .userId(userId)
                .writingId(writingId)
                .totalScore(totalScore)
                .grammaticalAccuracy(grammaticalAccuracy)
                .rewrittenContent(rewrittenContent)
                .strengths(strengths)
                .weaknesses(weaknesses)
                .commentEval(commentEval)
                .completedAt(LocalDateTime.now())
                .isCompleted(true)
                .status("EVALUATED")
                .build();
        
        log.info(" Sending writing evaluation result for user: {} writingId: {} - Score: {}",
            userId, writingId, totalScore);
        sendWritingProgress(progressData);
    }
    
    /**
     * Gửi thông báo hoàn thành writing
     */
    public void sendWritingCompleted(WritingProgressDto progressData) {
        progressData.setCompleted();
        
        log.info(" Sending writing completed message for user: {} writingId: {} - Score: {}",
            progressData.getUserId(), progressData.getWritingId(), progressData.getTotalScore());
        sendWritingProgress(progressData);
    }
}