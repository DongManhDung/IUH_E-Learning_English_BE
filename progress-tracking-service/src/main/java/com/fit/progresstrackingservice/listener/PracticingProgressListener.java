package com.fit.progresstrackingservice.listener;

import com.fit.progresstrackingservice.config.RabbitConfig;
import com.fit.progresstrackingservice.dto.AnswerPractingDTO;

import com.fit.progresstrackingservice.dto.PracticingSessionDTO;

import com.fit.progresstrackingservice.entity.PracticingSession;
import com.fit.progresstrackingservice.entity.UserPracticeAnswer;
import com.fit.progresstrackingservice.service.PracticingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Listener để nhận message tiến độ practicing từ practicing-service
 * Xử lý các hoạt động luyện tập từ vựng, ngữ pháp, câu, video
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PracticingProgressListener {
    
    private final PracticingSessionService practicingSessionService;
    
    @RabbitListener(queues = RabbitConfig.PRACTICING_QUEUE)
    public void handlePracticingProgress(PracticingSessionDTO progressDto) {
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
    private PracticingSession convertToEntity(PracticingSessionDTO dto) {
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
        if (dto.getAnswerPractingList() != null && !dto.getAnswerPractingList().isEmpty()) {
            // Lọc bỏ answers null
            List<AnswerPractingDTO> validAnswers = Optional.ofNullable(dto.getAnswerPractingList())
                    .orElse(Collections.emptyList())
                    .stream()
                    .filter(Objects::nonNull) // viết gọn thay vì answer -> answer != null
                    .toList(); // Java 16+

            if (!validAnswers.isEmpty()) {
                // Convert từ DTO sang entity
                List<UserPracticeAnswer> answerReadings = validAnswers.stream()
                        .map(a -> {
                            UserPracticeAnswer entity = new UserPracticeAnswer();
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
     * Tạo unique session ID từ userId và activityId
     */
    private Long generateSessionId(String userId, Long activityId) {
        long hash = Math.abs(userId.hashCode());
        return Long.valueOf(String.format("%d%d%d", 
            hash, activityId, System.currentTimeMillis() % 10000));
    }
}