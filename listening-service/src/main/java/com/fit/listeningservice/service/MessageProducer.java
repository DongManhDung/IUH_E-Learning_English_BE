package com.fit.listeningservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.listeningservice.configuration.RabbitConfig;
import com.fit.listeningservice.dto.ListeningProgressDto;
import com.fit.listeningservice.dto.ListeningToeicProgressDTO;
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
    /**
     * Gửi thông tin tiến độ listening toeic
     */
    public void sendListeningToeicProgress(ListeningToeicProgressDTO progressData) {
        try {

            String jsonMessage = objectMapper.writeValueAsString(progressData);


            rabbitTemplate.convertAndSend(
                    RabbitConfig.LEARNING_EXCHANGE,
                    RabbitConfig.LISTENING_ROUTING_KEY,
                    progressData
            );

            log.info("✅ Sent listening progress message for user: {} conversation: {}",jsonMessage);


        } catch (JsonProcessingException e) {
            log.error(" Failed to serialize listening progress message", e);
        } catch (Exception e) {
            log.error(" Failed to send listening progress for user: {} conversation: {} - Error: {}",
                    progressData.getUserId(), e.getMessage(), e);
        }
    }


    /**
     * Gửi thông tin tiến độ listening đến progress-tracking-service
     */
    public void sendListeningProgress(ListeningProgressDto progressData) {
        try {

            String jsonMessage = objectMapper.writeValueAsString(progressData);

            
            rabbitTemplate.convertAndSend(
                RabbitConfig.LEARNING_EXCHANGE, 
                RabbitConfig.LISTENING_ROUTING_KEY, 
                progressData
            );
            
        log.info("✅ Sent listening progress message for user: {} conversation: {}",jsonMessage);

                
        } catch (JsonProcessingException e) {
            log.error(" Failed to serialize listening progress message", e);
        } catch (Exception e) {
            log.error(" Failed to send listening progress for user: {} conversation: {} - Error: {}",
                progressData.getUserId(), progressData.getConversationId(), e.getMessage(), e);
        }
    }
    
    /**
     * Gửi thông báo bắt đầu conversation
     */
    public void sendConversationStarted(String userId, Long conversationId, Long testId, String partName) {
        ListeningProgressDto progressData = ListeningProgressDto.builder()
                .userId(userId)
                .conversationId(conversationId)
                .testId(testId)
                .partName(partName)
                .status("STARTED")
                .startTime(java.time.LocalDateTime.now())
                .build();
                
        log.info("🟢 Sending conversation started message for user: {} conversation: {}", userId, conversationId);
        sendListeningProgress(progressData);
    }
    
    /**
     * Gửi thông báo hoàn thành conversation
     */
    public void sendConversationCompleted(ListeningProgressDto progressData) {
        progressData.setStatus("COMPLETED");
        progressData.setCompletedAt(java.time.LocalDateTime.now());
        
        log.info("🟠 Sending conversation completed message for user: {} conversation: {}", 
            progressData.getUserId(), progressData.getConversationId());
        sendListeningProgress(progressData);
    }
    
    /**
     * Gửi thông báo bắt đầu test
     */
    public void sendTestStarted(String userId, Long testId, String testTitle, String partName) {
        ListeningProgressDto progressData = ListeningProgressDto.builder()
                .userId(userId)
                .testId(testId)
                .testTitle(testTitle)
                .partName(partName)
                .status("STARTED")
                .startTime(java.time.LocalDateTime.now())
                .build();
        
        log.info("🟢 Sending test started message for user: {} test: {}", userId, testId);        
        sendListeningProgress(progressData);
    }
    
    /**
     * Gửi thông báo hoàn thành test
     */
    public void sendTestCompleted(ListeningProgressDto progressData) {
        progressData.setStatus("COMPLETED");
        progressData.setCompletedAt(java.time.LocalDateTime.now());
        
        log.info("🟠 Sending test completed message for user: {} test: {}", 
            progressData.getUserId(), progressData.getTestId());
        sendListeningProgress(progressData);
    }
}