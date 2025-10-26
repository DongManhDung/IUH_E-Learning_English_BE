package com.fit.progresstrackingservice.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SpeakingEvaluationResponseDTO {
    private Long Id;
    private String transcript;
    private double pronunciationScore;
    private double contentScore;
    private double grammarScore;
    private double overallScore;
    private String feedback;
}
