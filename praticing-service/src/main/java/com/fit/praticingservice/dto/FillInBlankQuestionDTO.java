package com.fit.praticingservice.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FillInBlankQuestionDTO {
    private Long sentenceId;
    private String originalSentence;
    private String questionSentence;
    private List<String> answerWords;
}
