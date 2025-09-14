package com.fit.progresstrackingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ListeningProgressMessage {
    private Long userId;
    private Long testId;
    private Long conversationId;
    private String conversationName;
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
}