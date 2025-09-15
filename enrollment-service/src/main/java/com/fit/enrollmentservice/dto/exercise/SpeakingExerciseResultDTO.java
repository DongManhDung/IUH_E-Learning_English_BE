package com.fit.enrollmentservice.dto.exercise;

import lombok.*;

import java.util.UUID;


@Data
@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Builder
public class SpeakingExerciseResultDTO {
    private String transcript;
    private double score;
    private Long contentId;
    private String expectedAnswer;
    private String exerciseType;
    private Integer progressPercentage;
}
