package com.fit.enrollmentservice.dto.exercise;

import lombok.*;


@Data
@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Builder
public class ListeningExerciseResultDTO {
    private Long contentId;
    private String exerciseType;
    private String transcript;
    private String expectedAnswer;
    private String userAnswer;
    private double score;
    private String audioUrl;
    private int progressPercentage;
}
