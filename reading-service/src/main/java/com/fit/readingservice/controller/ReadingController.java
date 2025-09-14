package com.fit.readingservice.controller;

import com.fit.readingservice.dto.ReadingProgressDto;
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
     * Bắt đầu một section reading với item và question cụ thể
     */
    @PostMapping("/sections/{sectionId}/items/{itemId}/questions/{questionId}/start")
    public ResponseEntity<Object> startSectionWithQuestion(
            @PathVariable Long sectionId,
            @PathVariable Long itemId,
            @PathVariable Long questionId,
            @RequestParam Long userId) {
        
        log.info("Starting section {} item {} question {} for user {}", 
                sectionId, itemId, questionId, userId);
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
            @RequestParam Long userId) {
        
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
            @RequestParam Long userId) {
        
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
            @RequestParam Long userId,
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
            @RequestParam Long userId,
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
            @RequestParam Long userId,
            @RequestBody List<UserAnswer> userAnswers) {
        
        log.info("Completing section {} for user {} with {} answers (auto-select first item)", 
                sectionId, userId, userAnswers.size());
        ReadingProgressDto result = readingService.completeSection(userId, sectionId, userAnswers);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy thông tin question cụ thể trong item
     */
    // @GetMapping("/sections/{sectionId}/items/{itemId}/questions/{questionId}")
    // public ResponseEntity<Object> getQuestion(
    //         @PathVariable Long sectionId,
    //         @PathVariable Long itemId,
    //         @PathVariable Long questionId) {
        
    //     log.info("Getting question {} from section {} item {}", questionId, sectionId, itemId);
    //     Object question = readingService.getQuestionById(sectionId, itemId, questionId);
    //     return ResponseEntity.ok(question);
    // }
    
    /**
     * Lấy thông tin section
     */
    // @GetMapping("/sections/{sectionId}")
    // public ResponseEntity<Section> getSection(@PathVariable Long sectionId) {
    //     Section section = readingService.getSectionById(sectionId);
    //     return ResponseEntity.ok(section);
    // }
    
    
}