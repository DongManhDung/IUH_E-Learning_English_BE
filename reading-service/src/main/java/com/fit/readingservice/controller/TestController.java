package com.fit.readingservice.controller;

import com.fit.readingservice.dto.ReadingProgressDto;
import com.fit.readingservice.dto.UserAnswerDto;
import com.fit.readingservice.service.MessageProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class TestController {

    private final MessageProducer messageProducer;

    @PostMapping("/send-progress")
    public ResponseEntity<String> sendTestProgress(@RequestParam String userId,
                                                  @RequestParam(defaultValue = "1") Long testId,
                                                  @RequestParam(defaultValue = "1") Long sectionId) {
        try {
            // Tạo test data
            List<UserAnswerDto> answers = Arrays.asList(
                new UserAnswerDto(1, "A", "A", true),
                new UserAnswerDto(2, "B", "C", false),
                new UserAnswerDto(3, "C", "C", true)
            );
            
            ReadingProgressDto progressData = ReadingProgressDto.builder()
                    .userId(userId)
                    .testId(testId)
                    .sectionId(sectionId)
                    .sectionType("part1")
                    .startTime(LocalDateTime.now().minusMinutes(10))
                    .endTime(LocalDateTime.now())
                    .totalQuestions(3)
                    .correctAnswers(2)
                    .accuracy(66.67)
                    .completionPercentage(100)
                    .timeSpentSeconds(600L) // 10 minutes
                    .difficulty("intermediate")
                    .isCompleted(true)
                    .answers(answers)
                    .build();
            
            messageProducer.sendReadingProgress(progressData);
            
            return ResponseEntity.ok("✅ Test progress message sent successfully!");
        } catch (Exception e) {
            log.error("Failed to send test progress", e);
            return ResponseEntity.internalServerError()
                    .body("❌ Failed to send test progress: " + e.getMessage());
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Reading Service is running! 🚀");
    }
}