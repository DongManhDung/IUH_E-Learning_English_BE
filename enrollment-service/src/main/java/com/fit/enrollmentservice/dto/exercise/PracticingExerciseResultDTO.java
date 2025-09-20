package com.fit.enrollmentservice.dto.exercise;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PracticingExerciseResultDTO {
    private Long contentId;
    private Integer progressPercentage;
    private String audioUrl;
    private String message;
}
