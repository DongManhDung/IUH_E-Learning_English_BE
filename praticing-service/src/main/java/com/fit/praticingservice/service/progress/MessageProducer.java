package com.fit.praticingservice.service.progress;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.praticingservice.config.RabbitConfig;
import com.fit.praticingservice.dto.progress.PracticingProgressDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProducer {
    
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    
    public void sendProgressUpdate(PracticingProgressDto progressDto) {
        try {
            String message = objectMapper.writeValueAsString(progressDto);
            log.info("📤 Sending practicing progress message: {}", message);
            
            rabbitTemplate.convertAndSend(
                RabbitConfig.LEARNING_EXCHANGE, 
                RabbitConfig.PRACTICING_ROUTING_KEY, 
                progressDto
            );
            
            log.info("✅ Successfully sent practicing progress for user: {} - Activity: {} {} - Exercise: {}", 
                    progressDto.getUserId(), 
                    progressDto.getActivityType(),
                    progressDto.getActivityId(),
                    progressDto.getExerciseType());
        } catch (JsonProcessingException e) {
            log.error("❌ Error serializing practicing progress message", e);
        } catch (Exception e) {
            log.error("❌ Error sending practicing progress message to RabbitMQ", e);
        }
    }
    
    public void sendActivityStartMessage(PracticingProgressDto progressDto) {
        progressDto.setIsCompleted(false);
        progressDto.calculateMetrics();
        sendProgressUpdate(progressDto);
        log.info("🚀 Sent practicing activity START message for user: {} - Activity: {} {}", 
                progressDto.getUserId(), 
                progressDto.getActivityType(),
                progressDto.getActivityId());
    }
    
    public void sendActivityCompletionMessage(PracticingProgressDto progressDto) {
        progressDto.setIsCompleted(true);
        progressDto.calculateMetrics();
        sendProgressUpdate(progressDto);
        log.info("🎯 Sent practicing activity COMPLETION message for user: {} - Activity: {} {} - Accuracy: {}%", 
                progressDto.getUserId(), 
                progressDto.getActivityType(),
                progressDto.getActivityId(),
                progressDto.getAccuracy());
    }
}