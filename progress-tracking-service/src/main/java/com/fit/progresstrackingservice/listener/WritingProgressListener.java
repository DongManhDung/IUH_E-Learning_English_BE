package com.fit.progresstrackingservice.listener;


import com.fit.progresstrackingservice.config.RabbitConfig;
import com.fit.progresstrackingservice.dto.WritingSessionDTO;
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
    
    @RabbitListener(queues = RabbitConfig.WRITING_QUEUE)
    public void handleWritingProgress(WritingSessionDTO progressDto) {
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
    private WritingSession convertToEntity(WritingSessionDTO dto) {
        WritingSession session = new WritingSession();
        
        // Tạo unique ID từ userId và writingId
        session.setId(generateSessionId(dto.getUserId(), dto.getWritingId()));
        session.setUserId(dto.getUserId());
        session.setWritingId(dto.getWritingId());
        session.setStatus(dto.getStatus());
        session.setStartTime(dto.getStartTime());
        session.setCompletedAt(dto.getCompletedAt());
        session.setEndTime(dto.getCompletedAt());
        session.setIsCompleted(dto.getIsCompleted());
        session.setCompletionPercentage(dto.getCompletionPercentage() != null ? dto.getCompletionPercentage(): 0.0);
        
        // Xử lý nội dung và kết quả đánh giá
        if (dto.getUserContent() != null) {
            session.setUserContent(dto.getUserContent());
        }
        
        if (dto.getTimeSpentSeconds() != null) {
            session.setTimeSpentSeconds(dto.getTimeSpentSeconds());
        }
        

            session.setGrammaticalAccuracy(dto.getGrammaticalAccuracy());
            session.setRewrittenContent(dto.getRewrittenContent());
            session.setStrengths(dto.getStrengths());
            session.setWeaknesses(dto.getWeaknesses());
            session.setTotalScore(dto.getTotalScore());
            session.setCommentEval(dto.getCommentEval());

        
        return session;
    }
    
    /**
     * Tạo unique session ID từ userId và writingId
     */
    private Long generateSessionId(String userId, Long writingId) {
        long hash = Math.abs(userId.hashCode());
        return Long.valueOf(String.format("%d%d%d", 
            hash, writingId, System.currentTimeMillis() % 10000));
    }
}