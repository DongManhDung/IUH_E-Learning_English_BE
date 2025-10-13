package com.fit.praticingservice.dto.progress;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PracticingProgressDto {
    private String userId;
    private String activityType; // "word", "grammar", "sentence", "video"
    private Long activityId; // ID của word/grammar/sentence/video
    private String exerciseType; // "multiple_choice", "scramble", "matching", "fill_blank", etc.
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime endTime;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracy; // percentage (0-100)
    private Integer completionPercentage; // percentage (0-100)
    private Long timeSpentSeconds;
    private String difficulty; // "easy", "medium", "hard"
    private List<UserPracticeAnswerDto> answers;
    private Boolean isCompleted=false;
    
    // Constructor for starting activity
    public PracticingProgressDto(String userId, String activityType, Long activityId,
                               String exerciseType, String difficulty, Integer totalQuestions) {
        this.userId = userId;
        this.activityType = activityType;
        this.activityId = activityId;
        this.exerciseType = exerciseType;
        this.difficulty = difficulty;
        this.totalQuestions = totalQuestions;
        this.startTime = LocalDateTime.now();
        this.correctAnswers = 0;
        this.accuracy = 0.0;
        this.completionPercentage = 0;
        this.timeSpentSeconds = 0L;
        this.isCompleted = false;
    }
    
    // Calculate metrics
    public void calculateMetrics() {
        if (totalQuestions != null && totalQuestions > 0) {
            this.accuracy = (correctAnswers != null)
                    ? (correctAnswers.doubleValue() / totalQuestions.doubleValue()) * 100.0
                    : 0.0;

            boolean completed = Boolean.TRUE.equals(this.isCompleted);
            if (completed) {
                this.completionPercentage = 100;
            } else if (answers != null) {
                this.completionPercentage = (answers.size() * 100 / totalQuestions);
            } else {
                this.completionPercentage = 0;
            }
        }

        if (startTime != null && endTime != null) {
            this.timeSpentSeconds = java.time.Duration.between(startTime, endTime).getSeconds();
        }
    }
}