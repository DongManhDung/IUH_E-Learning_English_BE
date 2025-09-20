package com.fit.enrollmentservice.dto.exercise;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ReadingExerciseResultDTO {
    private Long contentId;
    private double score;
    private int progressPercentage;
    private String question;
    private String options;
    private String expectedAnswer;
    private String userAnswer;
}
