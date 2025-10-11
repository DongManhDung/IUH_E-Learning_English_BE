package com.fit.speakingservice.dto.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SpeakingEvaluationResponse {
    private String transcript;
    private double pronunciationScore;
    private double contentScore;
    private double grammarScore;
    private double overallScore;
    private String feedback;
}
