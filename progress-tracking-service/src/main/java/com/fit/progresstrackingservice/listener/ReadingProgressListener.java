package com.fit.progresstrackingservice.listener;

import com.fit.progresstrackingservice.config.RabbitConfig;
import com.fit.progresstrackingservice.dto.ReadingProgressDto;
import com.fit.progresstrackingservice.entity.ReadingSession;
import com.fit.progresstrackingservice.service.ReadingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener để nhận message tiến độ reading từ reading-service
 * Chuyển đổi và lưu thông tin vào ReadingSession entity
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReadingProgressListener {
    
    private final ReadingSessionService readingSessionService;
    
    @RabbitListener(queues = RabbitConfig.READING_PROGRESS_QUEUE)
    public void handleReadingProgress(ReadingProgressDto progressDto) {
        try {
            log.info("Nhận message tiến độ reading cho userId: {}, testId: {}", 
                progressDto.getUserId(), progressDto.getTestId());
            
            // Chuyển đổi DTO thành entity
            ReadingSession readingSession = convertToEntity(progressDto);
            
            // Lưu hoặc cập nhật session
            readingSessionService.saveOrUpdateSession(readingSession);
            
            log.info("Đã xử lý thành công message tiến độ reading cho userId: {}", progressDto.getUserId());
            
        } catch (Exception e) {
            log.error("Lỗi khi xử lý message tiến độ reading: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Chuyển đổi ReadingProgressDto thành ReadingSession entity
     */
    private ReadingSession convertToEntity(ReadingProgressDto dto) {
        ReadingSession session = new ReadingSession();
        
        // Tạo unique ID
        session.setId(generateSessionId(dto.getUserId(), dto.getTestId()));
        session.setUserId(String.valueOf(dto.getUserId()));
        session.setSessionId(dto.getSessionId());
        session.setTestId(String.valueOf(dto.getTestId()));
        session.setSectionId(dto.getSectionId());
        session.setQuestionId(dto.getQuestionId());
        session.setItemId(dto.getItemId());
        session.setSectionType(dto.getSectionType());
        session.setStatus(dto.getStatus());
        session.setStartTime(dto.getStartTime());
        session.setEndTime(dto.getEndTime());
        session.setCompletedAt(dto.getCompletedAt());
        session.setIsCompleted(dto.getIsCompleted());
        
        // Xử lý kết quả bài test
        session.setTotalQuestions(dto.getTotalQuestions());
        session.setCorrectAnswers(dto.getCorrectAnswers());
        session.setAccuracy(dto.getAccuracy());
        session.setCompletionPercentage(dto.getCompletionPercentage());
        session.setTimeSpentSeconds(dto.getTimeSpentSeconds());
        session.setTimeSpent(dto.getTimeSpent());
        session.setDifficulty(dto.getDifficulty());
        
        // Xử lý câu trả lời của user
        if (dto.getUserAnswers() != null) {
            session.setUserAnswers(dto.getUserAnswers());
        }
        
        // Set timestamps
        session.setCreatedAt(dto.getCreatedAt() != null ? dto.getCreatedAt() : session.getStartTime());
        session.setUpdatedAt(dto.getUpdatedAt() != null ? dto.getUpdatedAt() : session.getCompletedAt());
        
        return session;
    }
    
    /**
     * Tạo unique session ID từ userId và testId
     */
    private Long generateSessionId(Long userId, Long testId) {
        return Long.valueOf(String.format("%d%d%d", 
            userId, testId, System.currentTimeMillis() % 10000));
    }
}