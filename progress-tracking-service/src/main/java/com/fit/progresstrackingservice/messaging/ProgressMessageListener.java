package com.fit.progresstrackingservice.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.progresstrackingservice.dto.ListeningProgressMessage;
import com.fit.progresstrackingservice.dto.PracticingProgressMessage;
import com.fit.progresstrackingservice.dto.ReadingProgressMessage;
import com.fit.progresstrackingservice.entity.ListeningSession;
import com.fit.progresstrackingservice.entity.PracticingSession;
import com.fit.progresstrackingservice.entity.ReadingSession;
import com.fit.progresstrackingservice.mapper.ProgressMapper;
import com.fit.progresstrackingservice.repository.ListeningSessionRepository;
import com.fit.progresstrackingservice.repository.PracticingSessionRepository;
import com.fit.progresstrackingservice.repository.ReadingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProgressMessageListener {

    private final ObjectMapper objectMapper;
    private final ProgressMapper progressMapper;
    private final ReadingSessionRepository readingSessionRepository;
    private final ListeningSessionRepository listeningSessionRepository;
    private final PracticingSessionRepository practicingSessionRepository;

    @RabbitListener(queues = "reading.queue")
    public void handleReadingProgress(@Payload ReadingProgressMessage message) {
        
        log.info("📨 Received reading progress message via @Payload");
        
        // Null check for message
        if (message == null) {
            log.warn("⚠️ Received null reading progress message");
            return;
        }
        
        try {
            log.info("📊 Processing reading progress - UserID: {}, TestID: {}, SectionID: {}", 
                     message.getUserId(), message.getTestId(), message.getSectionId());
            
            // Convert message to entity using ProgressMapper
            ReadingSession session = progressMapper.toReadingSession(message);
            
            if (session == null) {
                log.error("❌ Failed to map message to ReadingSession");
                return;
            }
            
            // Save to DynamoDB
             readingSessionRepository.save(session);
            log.info("✅ Successfully saved reading session: {}", session.getSessionId());
            
        } catch (Exception e) {
            log.error("❌ Error processing reading progress message", e);
            // Don't rethrow - this would cause message rejection
        }
    }

    @RabbitListener(queues = "listening.queue")
    public void handleListeningProgress(@Payload ListeningProgressMessage message) {
        
        log.info("📨 Received listening progress message");
        
        if (message == null) {
            log.warn("⚠️ Received null listening progress message");
            return;
        }
        
        try {
            log.info("📊 Processing listening progress - UserID: {}, TestID: {}", 
                     message.getUserId(), message.getTestId());
            
            ListeningSession session = progressMapper.toListeningSession(message);
            
            if (session == null) {
                log.error("❌ Failed to map message to ListeningSession");
                return;
            }
            
             listeningSessionRepository.save(session);
            log.info("✅ Successfully saved listening session: {}", session.getSessionId());
            
        } catch (Exception e) {
            log.error("❌ Error processing listening progress message", e);
        }
    }

    @RabbitListener(queues = "practicing.queue")
    public void handlePracticingProgress(@Payload PracticingProgressMessage message) {
        
        log.info("📨 Received practicing progress message");
        
        if (message == null) {
            log.warn("⚠️ Received null practicing progress message");
            return;
        }
        
        try {
            log.info("📊 Processing practicing progress - UserID: {}, ActivityID: {}", 
                     message.getUserId(), message.getActivityId());
            
            PracticingSession session = progressMapper.toPracticingSession(message);
            
            if (session == null) {
                log.error("❌ Failed to map message to PracticingSession");
                return;
            }
            
            practicingSessionRepository.save(session);
            log.info("✅ Successfully saved practicing session: {}", session.getSessionId());
            
        } catch (Exception e) {
            log.error("❌ Error processing practicing progress message", e);
        }
    }

    @RabbitListener(queues = "speaking.queue")
    public void handleSpeakingProgress(String message) {
        try {
            log.info("Received speaking progress message: {}", message);
            // TODO: Implement speaking progress handling when speaking service is ready
            log.info("✅ Speaking progress handling - TODO");
        } catch (Exception e) {
            log.error("❌ Failed to process speaking progress message", e);
        }
    }

    @RabbitListener(queues = "writing.queue")
    public void handleWritingProgress(String message) {
        try {
            log.info("Received writing progress message: {}", message);
            // TODO: Implement writing progress handling when writing service is ready
            log.info("✅ Writing progress handling - TODO");
        } catch (Exception e) {
            log.error("❌ Failed to process writing progress message", e);
        }
    }
    
    // generateSessionId method moved to ProgressMapper
}