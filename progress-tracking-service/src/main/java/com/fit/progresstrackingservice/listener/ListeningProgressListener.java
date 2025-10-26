package com.fit.progresstrackingservice.listener;

import com.fit.progresstrackingservice.config.RabbitConfig;
import com.fit.progresstrackingservice.dto.IncorrectQuestionDTO;
import com.fit.progresstrackingservice.dto.ListeningToeicSessionDTO;
import com.fit.progresstrackingservice.entity.IncorrectQuestion;
import com.fit.progresstrackingservice.entity.ListeningToeicSession;
import com.fit.progresstrackingservice.service.ListeningToeicSessionService;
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
 * Listener để nhận message tiến độ listening từ listening-service
 * Xử lý và chuyển đổi thành ListeningSession entity
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ListeningProgressListener {
    

    private final ListeningToeicSessionService listeningToeicSessionService;




    @RabbitListener(queues = RabbitConfig.LISTENING_QUEUE)
    public void handleListeningProgress(ListeningToeicSessionDTO progressDto) {
        try {
            log.info("Nhận message tiến độ listening cho userId: {}, conversationId: {}, testId: {}", 
                progressDto.getUserId() );
            
            // Chuyển đổi DTO thành entity
            ListeningToeicSession listeningSession = convertToEntityToeic(progressDto);
            
            // Lưu hoặc cập nhật session
            listeningToeicSessionService.saveOrUpdateSessionToeic(listeningSession);
            
            log.info("Đã xử lý thành công message tiến độ listening cho userId: {}", progressDto.getUserId());
            
        } catch (Exception e) {
            log.error("Lỗi khi xử lý message tiến độ listening: {}", e.getMessage(), e);
        }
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
    private ListeningToeicSession convertToEntityToeic(ListeningToeicSessionDTO dto) {
        ListeningToeicSession session = new ListeningToeicSession();

        // Tạo unique ID
        session.setId(IdGenerator.generateRandomId());
        session.setUserId(dto.getUserId());
        session.setPartName(dto.getPartName());
        session.setCorrectAnswers(dto.getCorrectAnswers());
        session.setStatus(dto.getStatus());
        session.setCompletionPercentage(dto.getCompletionPercentage());
        session.setStartTime(dto.getStartTime());
        session.setCompletedAt(dto.getCompletedAt());
        // Xử lý kết quả listening
        session.setScore(dto.getScore());
        session.setTotalQuestions(dto.getTotalQuestions());
        session.setCorrectAnswers(dto.getCorrectAnswers());
        session.setTimeSpent(dto.getTimeSpent());
        session.setWrongCount(dto.getWrongCount());
//        session.se;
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



}