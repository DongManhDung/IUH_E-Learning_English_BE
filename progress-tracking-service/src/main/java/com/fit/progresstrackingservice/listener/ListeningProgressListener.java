package com.fit.progresstrackingservice.listener;

import com.fit.progresstrackingservice.config.RabbitConfig;
import com.fit.progresstrackingservice.dto.ListeningSessionDTO;
import com.fit.progresstrackingservice.entity.ListeningSession;
import com.fit.progresstrackingservice.service.ListeningSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener để nhận message tiến độ listening từ listening-service
 * Xử lý và chuyển đổi thành ListeningSession entity
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ListeningProgressListener {
    
    private final ListeningSessionService listeningSessionService;
    
    @RabbitListener(queues = RabbitConfig.LISTENING_QUEUE)
    public void handleListeningProgress(ListeningSessionDTO progressDto) {
        try {
            log.info("Nhận message tiến độ listening cho userId: {}, conversationId: {}, testId: {}", 
                progressDto.getUserId(), progressDto.getConversationId(), progressDto.getTestId());
            
            // Chuyển đổi DTO thành entity
            ListeningSession listeningSession = convertToEntity(progressDto);
            
            // Lưu hoặc cập nhật session
            listeningSessionService.saveOrUpdateSession(listeningSession);
            
            log.info("Đã xử lý thành công message tiến độ listening cho userId: {}", progressDto.getUserId());
            
        } catch (Exception e) {
            log.error("Lỗi khi xử lý message tiến độ listening: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Chuyển đổi ListeningProgressDto thành ListeningSession entity
     */
    private ListeningSession convertToEntity(ListeningSessionDTO dto) {
        ListeningSession session = new ListeningSession();
        
        // Tạo unique ID
        session.setId(generateSessionId(dto.getUserId(), dto.getConversationId(), dto.getTestId()));
        session.setUserId(dto.getUserId());
        session.setConversationId(dto.getConversationId());
        session.setTestId(dto.getTestId());
        session.setPartName(dto.getPartName());
        session.setTestTitle(dto.getTestTitle());
        session.setStatus(dto.getStatus());
        session.setStartTime(dto.getStartTime());
        session.setCompletedAt(dto.getCompletedAt());
        
        // Xử lý kết quả listening
        session.setScore(dto.getScore());
        session.setTotalQuestions(dto.getTotalQuestions());
        session.setCorrectAnswers(dto.getCorrectAnswers());
        session.setAccuracyPercent(dto.getAccuracyPercent());
        session.setTimeSpent(dto.getTimeSpent());
        session.setTranscript(dto.getTranscript());
        
        return session;
    }
    
    /**
     * Tạo unique session ID từ userId, conversationId và testId
     */
    private Long generateSessionId(String userId, Long conversationId, Long testId) {
        long hash = Math.abs(userId.hashCode()); // chuyển String userId thành số dương
        return Long.valueOf(String.format("%d%d%d%d",
                hash,
                conversationId != null ? conversationId : 0,
                testId != null ? testId : 0,
                System.currentTimeMillis() % 1000));
    }

}