package com.fit.progresstrackingservice.listener;

import com.fit.progresstrackingservice.config.RabbitConfig;

import com.fit.progresstrackingservice.dto.IncorrectQuestionDTO;
import com.fit.progresstrackingservice.dto.ReadingToeicSessionDTO;
import com.fit.progresstrackingservice.dto.UserAnswerDto;
import com.fit.progresstrackingservice.entity.IncorrectQuestion;
import com.fit.progresstrackingservice.entity.ReadingToeicSession;
import com.fit.progresstrackingservice.entity.UserAnswerReading;
import com.fit.progresstrackingservice.service.ReadingToeicSessionService;
import com.fit.progresstrackingservice.utils.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Listener để nhận message tiến độ reading từ reading-service
 * Chuyển đổi và lưu thông tin vào ReadingSession entity
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReadingProgressListener {

    private final ReadingToeicSessionService readingToeicSessionService;
    
    @RabbitListener(queues = RabbitConfig.READING_QUEUE)
    public void handleReadingToeicProgress(ReadingToeicSessionDTO progressDto) {
        try {
            log.info("Nhận message tiến độ reading cho userId: {}",
                progressDto.getUserId());
            
            // Chuyển đổi DTO thành entity
            ReadingToeicSession readingSession = convertToToeicEntity(progressDto);
            
            // Lưu hoặc cập nhật session
            readingToeicSessionService.saveOrUpdateSessionToeic(readingSession);
            
            log.info("Đã xử lý thành công message tiến độ reading cho userId: {}", progressDto.getUserId());
            
        } catch (Exception e) {
            log.error("Lỗi khi xử lý message tiến độ reading: {}", e.getMessage(), e);
        }
    }

    /**
     * Chuyển đổi ReadingProgressDto thành ReadingSession entity
     */
    private ReadingToeicSession convertToToeicEntity(ReadingToeicSessionDTO dto) {
        ReadingToeicSession session = new ReadingToeicSession();

        // Tạo unique ID
        session.setId(IdGenerator.generateRandomId());
        session.setUserId(dto.getUserId());
        session.setItemId(dto.getItemId());
        session.setSectionId(dto.getSectionId());
        session.setPart(dto.getPart());
        session.setStatus(dto.getStatus());
        session.setStartTime(dto.getStartTime());
        session.setEndTime(dto.getEndTime());
        session.setWrongCount(dto.getWrongCount());

        // Xử lý kết quả bài test
        session.setTotalQuestions(dto.getTotalQuestions());
        session.setCorrectAnswers(dto.getCorrectAnswers());
        session.setCompletionPercentage(dto.getCompletionPercentage());
        session.setTimeSpentSeconds(dto.getTimeSpentSeconds());

        if(dto.getIncorrectQuestions()!=null && dto.getIncorrectQuestions().size()>0){
                List<IncorrectQuestionDTO> incorrectQuestions= Optional.ofNullable(dto.getIncorrectQuestions())
                        .orElse(Collections.emptyList())
                        .stream()
                        .filter(Objects::nonNull)
                        .toList();
                if(!incorrectQuestions.isEmpty()){
                    List<IncorrectQuestion> questions=incorrectQuestions.stream()
                            .map(a->{
                                IncorrectQuestion entity= new IncorrectQuestion();
                                entity.setQuestionId(a.getQuestionId());
                                entity.setSelectedAnswer(a.getSelectedAnswer());
                                return entity;
                            })
                            .toList();
                    session.setIncorrectQuestions(questions);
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