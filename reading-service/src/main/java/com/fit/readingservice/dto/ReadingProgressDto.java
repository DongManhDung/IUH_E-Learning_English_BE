package com.fit.readingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadingProgressDto {
    // Core fields matching ReadingProgressMessage trong progress-tracking-service
    private String userId;
    private Long testId;
    private Long sectionId;
    private Long itemId; // Main field, not deprecated
    private Long questionId; // Thêm questionId để track câu hỏi cụ thể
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
    
    // Additional fields for full compatibility with JSON message
    private Long timeSpent; // Duplicate of timeSpentSeconds for compatibility
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private LocalDateTime completedAt; // Same as endTime for compatibility
    
    // Helper methods for compatibility
    public Long getTimeSpent() {
        return timeSpentSeconds != null ? timeSpentSeconds : timeSpent;
    }
    
    public void setTimeSpent(Long timeSpent) {
        this.timeSpent = timeSpent;
        this.timeSpentSeconds = timeSpent;
    }
    
    public LocalDateTime getCompletedAt() {
        return endTime != null ? endTime : completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
        this.endTime = completedAt;
    }
    
    public Double getScore() {
        return accuracy; // Map accuracy to score
    }

    public static class ReadingProgressToeicDTO {
    }
}