package com.fit.progresstrackingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReadingProgressMessage {
    private Long userId;
    private Long testId;
    private Long sectionId;
    private Long itemId; // ✅ Thêm itemId support
    private Long questionId; // ✅ Thêm questionId support
    private String sectionType; // "part1", "part2", "part3", "part4", "part5", "part6", "part7"
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracy;
    private Integer completionPercentage;
    private Long timeSpentSeconds;
    private String difficulty;
    private Boolean isCompleted;
    private List<UserAnswerDto> answers;
    
    // ✅ Additional fields for full compatibility with reading-service
    private Long timeSpent; // Duplicate of timeSpentSeconds for compatibility
    private String status; // STARTED, IN_PROGRESS, COMPLETED  
    private LocalDateTime completedAt; // Same as endTime for compatibility
}
