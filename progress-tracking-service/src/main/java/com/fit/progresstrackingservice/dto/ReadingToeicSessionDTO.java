package com.fit.progresstrackingservice.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fit.progresstrackingservice.constant.SectionTitle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReadingToeicSessionDTO {
    private Long Id;
    private String userId;
    private Long itemId;
    private Long sectionId;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private SectionTitle part;
    private Integer completionPercentage;
    private Long timeSpentSeconds;
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private List<IncorrectQuestionDTO> incorrectQuestions = new ArrayList<>();
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime endTime;
    private Integer wrongCount = 0; // số câu sai

}
