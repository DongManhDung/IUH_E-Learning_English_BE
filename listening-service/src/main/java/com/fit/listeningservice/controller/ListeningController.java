package com.fit.listeningservice.controller;

import com.fit.listeningservice.dto.IncorrectQuestionDTO;
import com.fit.listeningservice.dto.ListeningProgressDto;
import com.fit.listeningservice.dto.ListeningToeicProgressDTO;
import com.fit.listeningservice.dto.UserAnswer;
import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.service.ListeningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/listening-service/api/listening")
@RequiredArgsConstructor
@Slf4j
public class ListeningController {
    
    private final ListeningService listeningService;
    @PostMapping("/part-toeic/start")
    public ResponseEntity<Object> startPartToeicReading(
            @RequestParam String userId,
            @RequestParam String partName,
            @RequestParam Integer totalQuestions) {

        Object question = listeningService.startPartToeic(userId, partName, totalQuestions);
        return ResponseEntity.ok(question);
    }

    @PostMapping("/part-toeic/complete")
    public ResponseEntity<ListeningToeicProgressDTO> completePartToeic(
            @RequestParam String userId,
            @RequestParam String partName,
            @RequestParam Integer totalQuestions,
            @RequestParam(required = false) Long timeCompleted,
            @RequestBody(required = false) List<IncorrectQuestionDTO> incorrectQuestionDTOS
    ) {
        log.info("===> User {} completing TOEIC part {} [sectionId={}, itemId={}]",
                userId,partName,timeCompleted);

        ListeningToeicProgressDTO result = listeningService.completePartToeic(
                userId,
                 partName,
                totalQuestions,
                incorrectQuestionDTOS,
                timeCompleted
        );

        return ResponseEntity.ok(result);
    }
    /**
     * Bắt đầu một conversation listening
     */
    @PostMapping("/conversations/{conversationId}/start")
    public ResponseEntity<Conversation> startConversation(
            @PathVariable Long conversationId,
            @RequestParam String userId) {
        
        log.info("Starting conversation {} for user {}", conversationId, userId);
        Conversation conversation = listeningService.startConversation(userId, conversationId);
        return ResponseEntity.ok(conversation);
    }
    
    /**
     * Hoàn thành một conversation với câu trả lời
     */
    @PostMapping("/conversations/{conversationId}/complete")
    public ResponseEntity<ListeningProgressDto> completeConversation(
            @PathVariable Long conversationId,
            @RequestParam String userId,
            @RequestParam(required = false) String transcript,
            @RequestBody List<UserAnswer> userAnswers) {
        
        log.info("Completing conversation {} for user {} with {} answers", conversationId, userId, userAnswers.size());
        ListeningProgressDto result = listeningService.completeConversation(userId, conversationId, userAnswers, transcript);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Bắt đầu một test listening
     */
    @PostMapping("/tests/{testId}/start")
    public ResponseEntity<Test> startTest(
            @PathVariable Long testId,
            @RequestParam String userId) {
        
        log.info("Starting test {} for user {}", testId, userId);
        Test test = listeningService.startTest(userId, testId);
        return ResponseEntity.ok(test);
    }
    
    /**
     * Hoàn thành một test với kết quả từ các conversations
     */
    @PostMapping("/tests/{testId}/complete")
    public ResponseEntity<ListeningProgressDto> completeTest(
            @PathVariable Long testId,
            @RequestParam String userId,
            @RequestBody List<ListeningProgressDto> conversationResults) {
        
        log.info("Completing test {} for user {} with {} conversation results", testId, userId, conversationResults.size());
        ListeningProgressDto result = listeningService.completeTest(userId, testId, conversationResults);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy thông tin conversation
     */
    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<Conversation> getConversation(@PathVariable Long conversationId) {
        Conversation conversation = listeningService.getConversationById(conversationId);
        return ResponseEntity.ok(conversation);
    }
    
    /**
     * Lấy thông tin test
     */
    @GetMapping("/tests/{testId}")
    public ResponseEntity<Test> getTest(@PathVariable Long testId) {
        Test test = listeningService.getTestById(testId);
        return ResponseEntity.ok(test);
    }
    
    /**
     * Lấy tất cả conversations theo testId
     */
    @GetMapping("/tests/{testId}/conversations")
    public ResponseEntity<List<Conversation>> getConversationsByTestId(@PathVariable Long testId) {
        List<Conversation> conversations = listeningService.getConversationsByTestId(testId);
        return ResponseEntity.ok(conversations);
    }
    
    /**
     * Lấy tất cả tests
     */
    @GetMapping("/tests")
    public ResponseEntity<List<Test>> getAllTests() {
        List<Test> tests = listeningService.getAllTests();
        return ResponseEntity.ok(tests);
    }
}