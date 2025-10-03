package com.fit.progresstrackingservice.dto;


import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResultDialogueDTO {

    private Long dialogueId; // Biết user trả lời câu nào trong dialogue
    private String expectedAnswer;
    private String questionText;
    private String questionAudioUrl;
    private String userTranscript;
    private double accuracyPercent;
    private String feedback;
}
