package com.fit.listeningservice.service;

import com.fit.listeningservice.dto.ListeningProgressDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProducer {
    
    private final RabbitTemplate rabbitTemplate;
    
    @Value("${rabbitmq.exchange.progress:progress.exchange}")
    private String progressExchange;
    
    @Value("${rabbitmq.routing-key.listening:progress.listening}")
    private String listeningRoutingKey;
    
    /**
     * Gửi thông tin tiến độ listening đến progress-tracking-service
     */
    public void sendListeningProgress(ListeningProgressDto progressData) {
        try {
            log.info("Sending listening progress for user: {} conversation: {} status: {}", 
                progressData.getUserId(), progressData.getConversationId(), progressData.getStatus());
            
            rabbitTemplate.convertAndSend(progressExchange, listeningRoutingKey, progressData);
            
            log.info("Listening progress sent successfully to exchange: {} with routing key: {}", 
                progressExchange, listeningRoutingKey);
        } catch (Exception e) {
            log.error("Failed to send listening progress for user: {} conversation: {} - Error: {}", 
                progressData.getUserId(), progressData.getConversationId(), e.getMessage(), e);
        }
    }
    
    /**
     * Gửi thông báo bắt đầu conversation
     */
    public void sendConversationStarted(Long userId, Long conversationId, Long testId, String partName) {
        ListeningProgressDto progressData = ListeningProgressDto.builder()
                .userId(userId)
                .conversationId(conversationId)
                .testId(testId)
                .partName(partName)
                .status("STARTED")
                .startTime(java.time.LocalDateTime.now())
                .serviceType("LISTENING")
                .build();
                
        sendListeningProgress(progressData);
    }
    
    /**
     * Gửi thông báo hoàn thành conversation
     */
    public void sendConversationCompleted(ListeningProgressDto progressData) {
        progressData.setStatus("COMPLETED");
        progressData.setCompletedAt(java.time.LocalDateTime.now());
        sendListeningProgress(progressData);
    }
    
    /**
     * Gửi thông báo bắt đầu test
     */
    public void sendTestStarted(Long userId, Long testId, String testTitle, String partName) {
        ListeningProgressDto progressData = ListeningProgressDto.builder()
                .userId(userId)
                .testId(testId)
                .testTitle(testTitle)
                .partName(partName)
                .status("STARTED")
                .startTime(java.time.LocalDateTime.now())
                .serviceType("LISTENING")
                .build();
                
        sendListeningProgress(progressData);
    }
    
    /**
     * Gửi thông báo hoàn thành test
     */
    public void sendTestCompleted(ListeningProgressDto progressData) {
        progressData.setStatus("COMPLETED");
        progressData.setCompletedAt(java.time.LocalDateTime.now());
        sendListeningProgress(progressData);
    }
}