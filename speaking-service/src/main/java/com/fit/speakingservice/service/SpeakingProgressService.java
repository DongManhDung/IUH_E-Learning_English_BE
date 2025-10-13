package com.fit.speakingservice.service;

import com.fit.speakingservice.dto.SpeakingProgressDto;
import com.fit.speakingservice.dto.response.ResultDialogueDTO;
import com.fit.speakingservice.entity.Dialogue;
import com.fit.speakingservice.repository.DialogueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SpeakingProgressService {
    
    private final MessageProducer messageProducer;
    private final DialogueRepository dialogueRepository;

    /**
     * Bắt đầu speaking topic mới
     */
    public SpeakingProgressDto startDialogue(String userId, Long topicId,Long DialogueId) {
        Dialogue dio=dialogueRepository.findDialogueByIdAndTopicId(DialogueId, topicId).orElseThrow(()->new RuntimeException("Dialogue not found"));
        
        SpeakingProgressDto progress = new SpeakingProgressDto(userId, topicId,DialogueId);

        // Send start message
        messageProducer.sendDialogueStartMessage(userId, topicId, DialogueId);
        
        return progress;
    }
    

    /**
     * Hoàn thành recording cho dialogue
     */
    public SpeakingProgressDto completeDialogue(String userId, Long topicId, Long dialogueId, ResultDialogueDTO result,String difficulty ) {
        Dialogue dio=dialogueRepository.findDialogueByIdAndTopicId(dialogueId, topicId).orElseThrow(() -> new RuntimeException("Dialogue not found"));
        // Send  completed message
        SpeakingProgressDto progress=messageProducer.sendDialogueCompletionMessage(userId, topicId, dialogueId, result,difficulty);
        

        
        return progress;
    }
    


    

    



}