package com.fit.progresstrackingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ListeningToeicSessionDTO {
    private Long id;
    private String userId;
    private String partName;
    private Double score;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Integer completionPercentage;
    private Long timeSpent; // in seconds
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime completedAt;
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private Integer wrongCount = 0;
    private List<IncorrectQuestionDTO> incorrectQuestions = new ArrayList<>();

}
