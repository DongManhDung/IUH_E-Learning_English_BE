package com.fit.progresstrackingservice.mapper;

import com.fit.progresstrackingservice.dto.ListeningProgressMessage;
import com.fit.progresstrackingservice.dto.PracticingProgressMessage;
import com.fit.progresstrackingservice.dto.ReadingProgressMessage;
import com.fit.progresstrackingservice.dto.UserAnswerDto;
import com.fit.progresstrackingservice.entity.ListeningSession;
import com.fit.progresstrackingservice.entity.PracticingSession;
import com.fit.progresstrackingservice.entity.ReadingSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ProgressMapper {
    
    // Method nhận ReadingProgressMessage từ reading-service
    public ReadingSession toReadingSession(ReadingProgressMessage message) {
        ReadingSession session = new ReadingSession();
        
        try {
            session.setUserId(String.valueOf(message.getUserId()));
            session.setSessionId(generateSessionId("reading", message.getUserId(), message.getTestId()));
            session.setTestId(String.valueOf(message.getTestId()));
            session.setSectionId(message.getSectionId() != null ? String.valueOf(message.getSectionId()) : null);
            session.setSectionType(message.getSectionType());
            session.setStartTime(message.getStartTime());
            session.setEndTime(message.getEndTime());
            session.setTotalQuestions(message.getTotalQuestions());
            session.setCorrectAnswers(message.getCorrectAnswers());
            session.setAccuracy(message.getAccuracy());
            session.setCompletionPercentage(message.getCompletionPercentage());
            session.setTimeSpentSeconds(message.getTimeSpentSeconds());
            session.setDifficulty(message.getDifficulty());
            session.setCompleted(message.getIsCompleted());
            session.setCreatedAt(LocalDateTime.now());
            
            // ✅ Log itemId và questionId để debug
            if (message.getItemId() != null) {
                log.debug("✅ Processing progress with itemId: {}", message.getItemId());
            }
            if (message.getQuestionId() != null) {
                log.debug("✅ Processing progress with questionId: {}", message.getQuestionId());
            }
            
            // Convert UserAnswerDto list to simple string list
            if (message.getAnswers() != null) {
                List<String> answers = message.getAnswers().stream()
                        .map(answer -> String.format("Q%d:%s(%s)", 
                                answer.getQuestionNumber(), 
                                answer.getUserAnswer(), 
                                answer.getIsCorrect() ? "✓" : "✗"))
                        .collect(Collectors.toList());
                session.setUserAnswers(answers);
            }
            
            log.debug("✅ Mapped ReadingProgressMessage to ReadingSession: {} with itemId: {} questionId: {}", 
                session.getSessionId(), message.getItemId(), message.getQuestionId());
            
        } catch (Exception e) {
            log.error("❌ Error mapping ReadingProgressMessage to ReadingSession", e);
            // Create minimal session to prevent total failure
            session.setUserId("error");
            session.setSessionId(generateSessionId("reading", 0L, 0L));
            session.setCreatedAt(LocalDateTime.now());
        }
        
        return session;
    }
    
    // Method nhận generic object (backward compatibility)
    public ReadingSession toReadingSession(Object messageDto) {
        log.info("🔍 Processing object type: {}", messageDto != null ? messageDto.getClass().getSimpleName() : "null");
        
        if (messageDto instanceof ReadingProgressMessage) {
            return toReadingSession((ReadingProgressMessage) messageDto);
        } else {
            log.warn("⚠️ Unknown message type, creating minimal session");
            ReadingSession session = new ReadingSession();
            session.setUserId("unknown");
            session.setSessionId(generateSessionId("reading", 0L, 0L));
            session.setCreatedAt(LocalDateTime.now());
            return session;
        }
    }
    
    public ListeningSession toListeningSession(ListeningProgressMessage message) {
        ListeningSession session = new ListeningSession();
        
        session.setUserId(String.valueOf(message.getUserId()));
        session.setSessionId(generateSessionId("listening", message.getUserId(), message.getTestId()));
        session.setTestId(String.valueOf(message.getTestId()));
        session.setConversationId(message.getConversationId() != null ? String.valueOf(message.getConversationId()) : null);
        session.setConversationName(message.getConversationName());
        session.setStartTime(message.getStartTime());
        session.setEndTime(message.getEndTime());
        session.setTotalQuestions(message.getTotalQuestions());
        session.setCorrectAnswers(message.getCorrectAnswers());
        session.setAccuracy(message.getAccuracy());
        session.setCompletionPercentage(message.getCompletionPercentage());
        session.setTimeSpentSeconds(message.getTimeSpentSeconds());
        session.setDifficulty(message.getDifficulty());
        session.setCompleted(message.getIsCompleted());
        session.setCreatedAt(LocalDateTime.now());
        
        // Convert UserAnswerDto list to simple string list
        if (message.getAnswers() != null) {
            List<String> answers = message.getAnswers().stream()
                    .map(answer -> String.format("Q%d:%s(%s)", 
                            answer.getQuestionNumber(), 
                            answer.getUserAnswer(), 
                            answer.getIsCorrect() ? "✓" : "✗"))
                    .collect(Collectors.toList());
            session.setUserAnswers(answers);
        }
        
        return session;
    }
    
    public PracticingSession toPracticingSession(PracticingProgressMessage message) {
        PracticingSession session = new PracticingSession();
        
        session.setUserId(String.valueOf(message.getUserId()));
        session.setSessionId(generateSessionId("practicing", message.getUserId(), message.getActivityId()));
        session.setActivityType(message.getActivityType());
        session.setActivityId(String.valueOf(message.getActivityId()));
        session.setExerciseType(message.getExerciseType());
        session.setStartTime(message.getStartTime());
        session.setEndTime(message.getEndTime());
        session.setTotalQuestions(message.getTotalQuestions());
        session.setCorrectAnswers(message.getCorrectAnswers());
        session.setAccuracy(message.getAccuracy());
        session.setCompletionPercentage(message.getCompletionPercentage());
        session.setTimeSpentSeconds(message.getTimeSpentSeconds());
        session.setDifficulty(message.getDifficulty());
        session.setCompleted(message.getIsCompleted());
        session.setCreatedAt(LocalDateTime.now());
        
        // Convert UserAnswerDto list to simple string list
        if (message.getAnswers() != null) {
            List<String> answers = message.getAnswers().stream()
                    .map(answer -> String.format("Q%d:%s(%s)", 
                            answer.getQuestionNumber(), 
                            answer.getUserAnswer(), 
                            answer.getIsCorrect() ? "✓" : "✗"))
                    .collect(Collectors.toList());
            session.setUserAnswers(answers);
        }
        
        return session;
    }
    
    private String generateSessionId(String serviceType, Long userId, Long resourceId) {
        return String.format("%s_%s_%s_%s", 
            serviceType, 
            userId, 
            resourceId != null ? resourceId : "unknown",
            System.currentTimeMillis());
    }
}