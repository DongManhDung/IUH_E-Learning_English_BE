package com.fit.progresstrackingservice.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.progresstrackingservice.config.RabbitConfig;
//import com.fit.progresstrackingservice.dto.SpeakingProgressDto;
import com.fit.progresstrackingservice.dto.SpeakingToeicSessionDTO;
import com.fit.progresstrackingservice.entity.ResultDialogueSpeaking;
import com.fit.progresstrackingservice.entity.SpeakingEvaluationResponse;
import com.fit.progresstrackingservice.entity.SpeakingToeicSession;
import com.fit.progresstrackingservice.service.SpeakingToeicSessionService;
import com.fit.progresstrackingservice.utils.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener để nhận message tiến độ speaking từ speaking-service
 * Chuyển đổi message thành SpeakingSession entity và lưu vào DynamoDB
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SpeakingProgressListener {

    private  final SpeakingToeicSessionService speakingToeicSessionService;
    private final ObjectMapper objectMapper;
    
    @RabbitListener(queues = RabbitConfig.SPEAKING_QUEUE)
    public void handleSpeakingToeicProgress(SpeakingToeicSessionDTO progressDto) {
        try {
            log.info("Nhận message tiến độ speaking cho userId: {}, questionId: {}",
                progressDto.getUserId(), progressDto.getQuestionId());
            
            // Chuyển đổi DTO thành entity
            SpeakingToeicSession speakingSession = convertToToeicEntity(progressDto);
            
            // Lưu hoặc cập nhật session
            speakingToeicSessionService.saveOrUpdateSession(speakingSession);
            
            log.info("Đã xử lý thành công message tiến độ speaking cho userId: {}", progressDto.getUserId());
            
        } catch (Exception e) {
            log.error("Lỗi khi xử lý message tiến độ speaking: {}", e.getMessage(), e);
            // Có thể implement retry mechanism hoặc dead letter queue ở đây
        }
    }
    /**
     * Chuyển đổi SpeakingProgressToeicDto thành SpeakingToeicSession entity
     */
    private SpeakingToeicSession convertToToeicEntity(SpeakingToeicSessionDTO dto) {
        SpeakingToeicSession session = new SpeakingToeicSession();

        // Tạo unique ID từ userId, topicId và dialogueId
        session.setId(IdGenerator.generateRandomId());
        session.setUserId(dto.getUserId());
        session.setQuestionId(dto.getQuestionId());
        session.setStatus(dto.getStatus());
        session.setQuestionType(dto.getQuestionType());
        session.setStartTime(dto.getStartTime());
        session.setCompletedAt(dto.getCompletedAt());

        // Xử lý kết quả dialogue nếu có
        if (dto.getResultDiagues() != null) {
            // Convert ResultDialogueDTO to ResultDialogueSpeaking entity
            SpeakingEvaluationResponse resultDialogueDTO = new SpeakingEvaluationResponse();
            resultDialogueDTO.setFeedback(dto.getResultDiagues().getFeedback());
            resultDialogueDTO.setTranscript(dto.getResultDiagues().getTranscript());
            resultDialogueDTO.setContentScore(dto.getResultDiagues().getContentScore());
            resultDialogueDTO.setGrammarScore(dto.getResultDiagues().getGrammarScore());
            resultDialogueDTO.setOverallScore(dto.getResultDiagues().getOverallScore());
            resultDialogueDTO.setPronunciationScore(dto.getResultDiagues().getPronunciationScore());
            session.setResultDiagues(resultDialogueDTO);
        }

        return session;
    }


    /**
     * Tạo unique session ID từ userId, topicId và dialogueId
     */
    private Long generateSessionId(String userId, Long topicId, Long dialogueId) {
        // Tạo ID unique bằng cách kết hợp các giá trị
        long hash = Math.abs(userId.hashCode());
        return Long.valueOf(String.format("%d%d%d%d", 
            hash, topicId, dialogueId, System.currentTimeMillis() % 1000));
    }
}