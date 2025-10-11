package com.fit.progresstrackingservice.listener;

import com.fit.progresstrackingservice.config.RabbitConfig;

import com.fit.progresstrackingservice.dto.ReadingSessionDTO;
import com.fit.progresstrackingservice.dto.UserAnswerDto;
import com.fit.progresstrackingservice.entity.ReadingSession;
import com.fit.progresstrackingservice.entity.UserAnswerReading;
import com.fit.progresstrackingservice.service.ReadingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Listener để nhận message tiến độ reading từ reading-service
 * Chuyển đổi và lưu thông tin vào ReadingSession entity
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReadingProgressListener {
    
    private final ReadingSessionService readingSessionService;
    
    @RabbitListener(queues = RabbitConfig.READING_QUEUE)
    public void handleReadingProgress(ReadingSessionDTO progressDto) {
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
    private ReadingSession convertToEntity(ReadingSessionDTO dto) {
        ReadingSession session = new ReadingSession();
        
        // Tạo unique ID
        session.setId(generateSessionId(dto.getUserId(), dto.getTestId()));
        session.setUserId(dto.getUserId());
        session.setSectionId(dto.getSectionId());
        session.setTestId(dto.getTestId());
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

        if (dto.getAnswers() != null && !dto.getAnswers().isEmpty()) {
            // Lọc bỏ answers null
            List<UserAnswerDto> validAnswers = Optional.ofNullable(dto.getAnswers())
                    .orElse(Collections.emptyList())
                    .stream()
                    .filter(Objects::nonNull) // viết gọn thay vì answer -> answer != null
                    .toList(); // Java 16+

            if (!validAnswers.isEmpty()) {
                // Convert từ DTO sang entity
                List<UserAnswerReading> answerReadings = validAnswers.stream()
                        .map(a -> {
                            UserAnswerReading entity = new UserAnswerReading();
                            entity.setUserAnswer(a.getUserAnswer()); // gán field cần thiết
                            entity.setCorrectAnswer(a.getCorrectAnswer()); // ví dụ có correctAnswer
                            entity.setIsCorrect(a.getIsCorrect());
                            entity.setQuestionNumber(a.getQuestionNumber());
                            return entity;
                        })
                        .toList();

                // Gắn vào session
                session.setAnswers(answerReadings);
            }
        }


        return session;
    }
    
    /**
     * Tạo unique session ID từ userId và testId
     */
    private Long generateSessionId(String userId, Long testId) {
        long hash = Math.abs(userId.hashCode());
        return Long.valueOf(String.format("%d%d%d", 
            hash, testId, System.currentTimeMillis() % 10000));
    }
}