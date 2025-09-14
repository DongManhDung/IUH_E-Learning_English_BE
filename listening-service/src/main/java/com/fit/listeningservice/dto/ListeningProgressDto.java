package com.fit.listeningservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListeningProgressDto {
    private Long userId;
    private Long conversationId;
    private Long testId;
    private String partName;
    private String testTitle;
    private Double score;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracyPercent;
    private Long timeSpent; // in seconds
    private LocalDateTime startTime;
    private LocalDateTime completedAt;
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private String transcript;
    private String serviceType = "LISTENING"; // Để progress-tracking-service biết đây là listening
}