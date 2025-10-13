package com.fit.listeningservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
    private String userId;
    private Long conversationId;
    private Long testId;
    private String partName;
    private String testTitle;
    private Double score;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracyPercent;
    private Long timeSpent; // in seconds
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime completedAt;
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private String transcript;

}