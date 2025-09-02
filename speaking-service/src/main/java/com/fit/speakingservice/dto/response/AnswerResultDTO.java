package com.fit.speakingservice.dto.response;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AnswerResultDTO {
    private Long dialogueId; // Biết user trả lời câu nào trong dialogue
    private String expectedAnswer;
    private String questionText;
    private String questionAudioUrl;
    private String userTranscript;
    private double accuracyPercent;
    private List<WordResult> wordResults;
    private String feedback;
}
