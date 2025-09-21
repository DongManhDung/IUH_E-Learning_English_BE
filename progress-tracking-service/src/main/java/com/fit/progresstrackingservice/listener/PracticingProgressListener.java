package com.fit.progresstrackingservice.listener;

import com.fit.progresstrackingservice.config.RabbitConfig;
import com.fit.progresstrackingservice.dto.PracticingProgressDto;
import com.fit.progresstrackingservice.entity.PracticingSession;
import com.fit.progresstrackingservice.service.PracticingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener để nhận message tiến độ practicing từ practicing-service
 * Xử lý các hoạt động luyện tập từ vựng, ngữ pháp, câu, video
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PracticingProgressListener {
    
    private final PracticingSessionService practicingSessionService;
    
    @RabbitListener(queues = RabbitConfig.PRACTICING_PROGRESS_QUEUE)
    public void handlePracticingProgress(PracticingProgressDto progressDto) {
        try {
            log.info("Nhận message tiến độ practicing cho userId: {}, activityType: {}, activityId: {}", 
                progressDto.getUserId(), progressDto.getActivityType(), progressDto.getActivityId());
            
            // Chuyển đổi DTO thành entity
            PracticingSession practicingSession = convertToEntity(progressDto);
            
            // Lưu hoặc cập nhật session
            practicingSessionService.saveOrUpdateSession(practicingSession);
            
            log.info("Đã xử lý thành công message tiến độ practicing cho userId: {}", progressDto.getUserId());
            
        } catch (Exception e) {
            log.error("Lỗi khi xử lý message tiến độ practicing: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Chuyển đổi PracticingProgressDto thành PracticingSession entity
     */
    private PracticingSession convertToEntity(PracticingProgressDto dto) {
        PracticingSession session = new PracticingSession();
        
        // Tạo unique ID
        session.setId(generateSessionId(dto.getUserId(), dto.getActivityId()));
        session.setUserId(dto.getUserId());
        session.setActivityType(dto.getActivityType());
        session.setActivityId(dto.getActivityId());
        session.setExerciseType(dto.getExerciseType());
        session.setStartTime(dto.getStartTime());
        session.setEndTime(dto.getEndTime());
        session.setIsCompleted(dto.getIsCompleted());
        
        // Xử lý kết quả bài tập
        session.setTotalQuestions(dto.getTotalQuestions());
        session.setCorrectAnswers(dto.getCorrectAnswers());
        session.setAccuracy(dto.getAccuracy());
        session.setCompletionPercentage(dto.getCompletionPercentage());
        session.setTimeSpentSeconds(dto.getTimeSpentSeconds());
        session.setDifficulty(dto.getDifficulty());
        
        // Xử lý danh sách câu trả lời của user
        if (dto.getAnswers() != null) {
            session.setAnswers(dto.getAnswers());
        }
        
        return session;
    }
    
    /**
     * Tạo unique session ID từ userId và activityId
     */
    private Long generateSessionId(Long userId, Long activityId) {
        return Long.valueOf(String.format("%d%d%d", 
            userId, activityId, System.currentTimeMillis() % 10000));
    }
}