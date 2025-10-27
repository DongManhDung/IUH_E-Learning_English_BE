package com.fit.readingservice.controller;

import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.dto.IncorrectQuestionDTO;
import com.fit.readingservice.dto.ReadingProgressDto;
import com.fit.readingservice.dto.ReadingProgressToeicDTO;
import com.fit.readingservice.dto.UserAnswer;
import com.fit.readingservice.entity.Section;
import com.fit.readingservice.service.ReadingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reading-service/api/reading")
@RequiredArgsConstructor
@Slf4j
public class ReadingController {
    
    private final ReadingService readingService;
    /**
     * Bắt đầu một part toeic
     */
    @PostMapping("/part-toeic/start")
    public ResponseEntity<Object> startPartToeicReading(
            @RequestParam String userId,
            @RequestParam SectionTitle sectionTitle,
            @RequestParam Integer totalQuestions,
            @RequestParam(required = false) Long itemId,
            @RequestParam(required = false) Long sectionId) {

        Object question = readingService.startPartToeic(userId, itemId, sectionId, sectionTitle, totalQuestions);
        return ResponseEntity.ok(question);
    }
    @PostMapping("/part-toeic/complete")
    public ResponseEntity<ReadingProgressToeicDTO> completePartToeic(
            @RequestParam String userId,
            @RequestParam SectionTitle sectionTitle,
            @RequestParam Integer totalQuestions,
            @RequestParam(required = false) Long timeCompleted,
            @RequestParam(required = false) Long itemId,
            @RequestParam(required = false) Long sectionId,
            @RequestBody(required = false) List<IncorrectQuestionDTO> incorrectQuestionDTOS
    ) {
        log.info("===> User {} completing TOEIC part {} [sectionId={}, itemId={}]",
                userId, sectionTitle, sectionId, itemId);

        ReadingProgressToeicDTO result = readingService.completePartToeic(
                userId,
                itemId,
                sectionId,
                sectionTitle,
                totalQuestions,
                timeCompleted,
                incorrectQuestionDTOS
        );

        return ResponseEntity.ok(result);
    }
    /**
     * Bắt đầu một section reading với item và question cụ thể
     */
    @PostMapping("/sections/{sectionId}/items/{itemId}/questions/{questionId}/start")
    public ResponseEntity<Object> startSectionWithQuestion(
            @PathVariable Long sectionId,
            @PathVariable Long itemId,
            @PathVariable Long questionId,
            @RequestParam String userId) {

        Object question = readingService.startSectionWithQuestion(userId, sectionId, itemId, questionId);
        return ResponseEntity.ok(question);
    }

    /**
     * Bắt đầu một section reading với item cụ thể
     */
    @PostMapping("/sections/{sectionId}/items/{itemId}/start")
    public ResponseEntity<Section> startSectionWithItem(
            @PathVariable Long sectionId,
            @PathVariable Long itemId,
            @RequestParam String userId) {
        
        log.info("Starting section {} item {} for user {}", sectionId, itemId, userId);
        Section section = readingService.startSection(userId, sectionId, itemId);
        return ResponseEntity.ok(section);
    }
    
    /**
     * Bắt đầu một section reading (auto-select first item)
     */
    @PostMapping("/sections/{sectionId}/start")
    public ResponseEntity<Section> startSection(
            @PathVariable Long sectionId,
            @RequestParam String userId) {
        
        log.info("Starting section {} for user {} (auto-select first item)", sectionId, userId);
        Section section = readingService.startSection(userId, sectionId);
        return ResponseEntity.ok(section);
    }
    
    /**
     * Hoàn thành một section với item và question cụ thể
     */
    @PostMapping("/sections/{sectionId}/items/{itemId}/questions/{questionId}/complete")
    public ResponseEntity<ReadingProgressDto> completeSectionWithQuestion(
            @PathVariable Long sectionId,
            @PathVariable Long itemId,
            @PathVariable Long questionId,
            @RequestParam String userId,
            @RequestBody List<UserAnswer> userAnswers) {
        
        log.info("Completing section {} item {} question {} for user {} with {} answers", 
                sectionId, itemId, questionId, userId, userAnswers.size());
        ReadingProgressDto result = readingService.completeSectionWithQuestion(userId, sectionId, itemId, questionId, userAnswers);
        return ResponseEntity.ok(result);
    }

    /**
     * Hoàn thành một section với item cụ thể
     */
    @PostMapping("/sections/{sectionId}/items/{itemId}/complete")
    public ResponseEntity<ReadingProgressDto> completeSectionWithItem(
            @PathVariable Long sectionId,
            @PathVariable Long itemId,
            @RequestParam String userId,
            @RequestBody List<UserAnswer> userAnswers) {
        
        log.info("Completing section {} item {} for user {} with {} answers", 
                sectionId, itemId, userId, userAnswers.size());
        ReadingProgressDto result = readingService.completeSection(userId, sectionId, itemId, userAnswers);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Hoàn thành một section với câu trả lời (auto-select first item)
     */
    @PostMapping("/sections/{sectionId}/complete")
    public ResponseEntity<ReadingProgressDto> completeSection(
            @PathVariable Long sectionId,
            @RequestParam String userId,
            @RequestBody List<UserAnswer> userAnswers) {
        
        log.info("Completing section {} for user {} with {} answers (auto-select first item)", 
                sectionId, userId, userAnswers.size());
        ReadingProgressDto result = readingService.completeSection(userId, sectionId, userAnswers);
        return ResponseEntity.ok(result);
    }
    

    
    
}