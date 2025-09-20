package com.fit.enrollmentservice.dto.exercise;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WritingExerciseResultDTO {
    private Long contentId;
    private String question;
    private double score;
    private int progressPercentage;
    private String userContent;
    private String imageUrl;
    private String feedback;
}
