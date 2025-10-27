package com.fit.speakingservice.controller;

import com.fit.speakingservice.constant.QuestionType;
import com.fit.speakingservice.dto.SpeakingProgressDto;
import com.fit.speakingservice.dto.SpeakingToeicProgressDTO;
import com.fit.speakingservice.dto.response.ResultDialogueDTO;
import com.fit.speakingservice.dto.response.SpeakingEvaluationResponse;
import com.fit.speakingservice.service.SpeakingProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/speaking-service/api/progress")
@RequiredArgsConstructor
public class SpeakingProgressController {
    
    private final SpeakingProgressService speakingProgressService;
    /**
     * Bắt đầu recording part toeic
     */
    @PostMapping("/part-toeic/start")
    public ResponseEntity<SpeakingToeicProgressDTO> startSpeakingPart(
            @RequestParam String userId,
            @RequestParam Long questionId,
            @RequestParam QuestionType questionType) {

        SpeakingToeicProgressDTO progress = speakingProgressService.startPartToeic(userId, questionId,questionType);

        if (progress == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(progress);
    }
    /**
     * Hoàn thành speaking part toeic
     */
    @PostMapping("/part-toeic/complete")
    public ResponseEntity<SpeakingToeicProgressDTO> completeSpeakingPart(
            @RequestParam String userId,
            @RequestParam Long questionId,
            @RequestParam QuestionType questionType,
            @RequestBody SpeakingEvaluationResponse result) {

        SpeakingToeicProgressDTO progress = speakingProgressService.CompletedPartToeic(userId,questionId,questionType,result);

        if (progress == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(progress);
    }
    /**
     * Bắt đầu recording
     * POST /api/speaking/progress/record/start
     */
    @PostMapping("/start")
    public ResponseEntity<SpeakingProgressDto> startRecording(
            @RequestParam String userId,
            @RequestParam Long topicId,
            @RequestParam Long dialogueId) {
        
        SpeakingProgressDto progress = speakingProgressService.startDialogue(userId, topicId, dialogueId);
        
        if (progress == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(progress);
    }
    /**
     * Hoàn thành speaking
     * POST /api/speaking/progress/complete
     */
    @PostMapping("/complete")
    public ResponseEntity<SpeakingProgressDto> completePart(
            @RequestParam String userId,
            @RequestParam Long topicId,
            @RequestParam Long dialogueId,
            @RequestParam(required = false) String difficulty,
            @RequestBody ResultDialogueDTO result) {
        
        SpeakingProgressDto progress = speakingProgressService.completeDialogue(userId,topicId,dialogueId,result,difficulty);
        
        if (progress == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(progress);
    }




}