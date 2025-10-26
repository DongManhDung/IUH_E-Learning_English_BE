package com.fit.speakingservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.speakingservice.config.RabbitConfig;
import com.fit.speakingservice.dto.SpeakingProgressDto;
import com.fit.speakingservice.dto.SpeakingToeicProgressDTO;
import com.fit.speakingservice.dto.response.ResultDialogueDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProducer {
    
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    /**
     * Gửi thông tin tiến độ speaking toeic đến progress-tracking-service
     */
    public void sendSpeakingToeicProgressMessage(SpeakingToeicProgressDTO progressDto) {
        try {

            rabbitTemplate.convertAndSend(
                    RabbitConfig.LEARNING_EXCHANGE,
                    RabbitConfig.SPEAKING_ROUTING_KEY,
                    progressDto
            );

        } catch (Exception e) {

            throw new RuntimeException("Failed to send speaking progress message", e);
        }
    }
    /**
     * Gửi thông tin tiến độ speaking đến progress-tracking-service
     */
    public void sendSpeakingProgressMessage( SpeakingProgressDto progressDto) {
        try {

            rabbitTemplate.convertAndSend(
                RabbitConfig.LEARNING_EXCHANGE,
                RabbitConfig.SPEAKING_ROUTING_KEY,
                progressDto
            );

        } catch (Exception e) {

            throw new RuntimeException("Failed to send speaking progress message", e);
        }
    }
    

    // Method for starting a topic
    public SpeakingProgressDto sendDialogueStartMessage(String userId, Long topicId, Long dialogueId) {
        SpeakingProgressDto pro=SpeakingProgressDto.builder()
                .userId(userId)
                .topicId(topicId)
                .dialogueId(dialogueId)
                .status("STARTED")
                .startTime(LocalDateTime.now())
                .build();


        sendSpeakingProgressMessage(pro);
        return pro;
    }
    
    // Method for completing a dialogue with results
    public SpeakingProgressDto sendDialogueCompletionMessage(String userId, Long topicId, Long dialogueId,
                                            ResultDialogueDTO resultDialogues,String difficulty) {
        SpeakingProgressDto progressDto=SpeakingProgressDto.builder()
                .userId(userId)
                .topicId(topicId)
                .dialogueId(dialogueId)
                .status("COMPLETED")
                .completedAt(LocalDateTime.now())
                .difficulty(difficulty != null && !difficulty.isEmpty() ? difficulty : null)
                .isCompleted(true)
                .resultDiagues(resultDialogues)
                .build();


        sendSpeakingProgressMessage(progressDto);
        return progressDto;
    }
}