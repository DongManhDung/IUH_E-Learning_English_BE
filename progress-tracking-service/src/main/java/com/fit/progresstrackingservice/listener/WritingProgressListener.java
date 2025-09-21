package com.fit.progresstrackingservice.listener;

import com.fit.progresstrackingservice.config.RabbitConfig;
import com.fit.progresstrackingservice.dto.WritingProgressDto;
import com.fit.progresstrackingservice.entity.WritingSession;
import com.fit.progresstrackingservice.service.WritingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Listener để nhận message tiến độ writing từ writing-service
 * Xử lý và lưu thông tin progress vào WritingSession entity
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class WritingProgressListener {
    
    private final WritingSessionService writingSessionService;
    
    @RabbitListener(queues = RabbitConfig.WRITING_PROGRESS_QUEUE)
    public void handleWritingProgress(WritingProgressDto progressDto) {
        try {
            log.info("Nhận message tiến độ writing cho userId: {}, writingId: {}", 
                progressDto.getUserId(), progressDto.getWritingId());
            
            // Chuyển đổi DTO thành entity
            WritingSession writingSession = convertToEntity(progressDto);
            
            // Lưu hoặc cập nhật session
            writingSessionService.saveOrUpdateSession(writingSession);
            
            log.info("Đã xử lý thành công message tiến độ writing cho userId: {}", progressDto.getUserId());
            
        } catch (Exception e) {
            log.error("Lỗi khi xử lý message tiến độ writing: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Chuyển đổi WritingProgressDto thành WritingSession entity
     */
    private WritingSession convertToEntity(WritingProgressDto dto) {
        WritingSession session = new WritingSession();
        
        // Tạo unique ID từ userId và writingId
        session.setId(generateSessionId(dto.getUserId(), dto.getWritingId()));
        session.setUserId(String.valueOf(dto.getUserId()));
        session.setWritingId(dto.getWritingId());
        session.setStatus(dto.getStatus());
        session.setStartTime(dto.getStartTime());
        session.setCompletedAt(dto.getCompletedAt());
        session.setEndTime(dto.getEndTime());
        session.setIsCompleted(dto.getIsCompleted());
        session.setCompletionPercentage(dto.getProgress() != null ? dto.getProgress().doubleValue() : 0.0);
        
        // Xử lý nội dung và kết quả đánh giá
        if (dto.getUserContent() != null) {
            session.setUserContent(dto.getUserContent());
        }
        
        if (dto.getTimeSpentSeconds() != null) {
            session.setTimeSpentSeconds(dto.getTimeSpentSeconds());
        }
        
        // Xử lý kết quả evaluation nếu có
        if (dto.getEvaluationResult() != null) {
            var result = dto.getEvaluationResult();
            session.setGrammaticalAccuracy(result.getGrammaticalAccuracy());
            session.setRewrittenContent(result.getRewrittenContent());
            session.setStrengths(result.getStrengths());
            session.setWeaknesses(result.getWeaknesses());
            session.setTotalScore(result.getTotalScore());
            session.setCommentEval(result.getCommentEval());
        }
        
        return session;
    }
    
    /**
     * Tạo unique session ID từ userId và writingId
     */
    private Long generateSessionId(Long userId, Long writingId) {
        return Long.valueOf(String.format("%d%d%d", 
            userId, writingId, System.currentTimeMillis() % 10000));
    }
}