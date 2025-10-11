package com.fit.progresstrackingservice.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.progresstrackingservice.config.RabbitConfig;
import com.fit.progresstrackingservice.dto.ResultDialogueDTO;
//import com.fit.progresstrackingservice.dto.SpeakingProgressDto;
import com.fit.progresstrackingservice.dto.SpeakingSessionDTO;
import com.fit.progresstrackingservice.entity.ResultDialogueSpeaking;
import com.fit.progresstrackingservice.entity.SpeakingSession;
import com.fit.progresstrackingservice.service.SpeakingSessionService;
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
    
    private final SpeakingSessionService speakingSessionService;
    private final ObjectMapper objectMapper;
    
    @RabbitListener(queues = RabbitConfig.SPEAKING_QUEUE)
    public void handleSpeakingProgress(SpeakingSessionDTO progressDto) {
        try {
            log.info("Nhận message tiến độ speaking cho userId: {}, topicId: {}, dialogueId: {}", 
                progressDto.getUserId(), progressDto.getTopicId(), progressDto.getDialogueId());
            
            // Chuyển đổi DTO thành entity
            SpeakingSession speakingSession = convertToEntity(progressDto);
            
            // Lưu hoặc cập nhật session
            speakingSessionService.saveOrUpdateSession(speakingSession);
            
            log.info("Đã xử lý thành công message tiến độ speaking cho userId: {}", progressDto.getUserId());
            
        } catch (Exception e) {
            log.error("Lỗi khi xử lý message tiến độ speaking: {}", e.getMessage(), e);
            // Có thể implement retry mechanism hoặc dead letter queue ở đây
        }
    }
    
    /**
     * Chuyển đổi SpeakingProgressDto thành SpeakingSession entity
     */
    private SpeakingSession convertToEntity(SpeakingSessionDTO dto) {
        SpeakingSession session = new SpeakingSession();
        
        // Tạo unique ID từ userId, topicId và dialogueId
        session.setId(generateSessionId(dto.getUserId(), dto.getTopicId(), dto.getDialogueId()));
        session.setUserId(dto.getUserId());
        session.setTopicId(dto.getTopicId());
        session.setDialogueId(dto.getDialogueId());
        session.setStatus(dto.getStatus());
        session.setDifficulty(dto.getDifficulty());
        session.setIsCompleted(dto.getIsCompleted());
        session.setStartTime(dto.getStartTime());
        session.setCompletedAt(dto.getCompletedAt());
        
        // Xử lý kết quả dialogue nếu có
        if (dto.getResultDialogueDTO() != null) {
            // Convert ResultDialogueDTO to ResultDialogueSpeaking entity
           ResultDialogueSpeaking resultDialogueDTO = new ResultDialogueSpeaking();
            resultDialogueDTO.setDialogueId(dto.getDialogueId());
            resultDialogueDTO.setExpectedAnswer(dto.getResultDialogueDTO().getExpectedAnswer());
            resultDialogueDTO.setQuestionText(dto.getResultDialogueDTO().getQuestionText());
            resultDialogueDTO.setQuestionAudioUrl(dto.getResultDialogueDTO().getQuestionAudioUrl());
            resultDialogueDTO.setUserTranscript(dto.getResultDialogueDTO().getUserTranscript());
            resultDialogueDTO.setAccuracyPercent(dto.getResultDialogueDTO().getAccuracyPercent());
            resultDialogueDTO.setFeedback(dto.getResultDialogueDTO().getFeedback());
            session.setResultDialogueSpeaking(resultDialogueDTO);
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