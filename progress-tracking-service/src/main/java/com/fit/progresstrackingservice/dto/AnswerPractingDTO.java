package com.fit.progresstrackingservice.dto;


import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AnswerPractingDTO {
    private Integer questionNumber;
    private String questionText;
    private String userAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
    private String questionType; // "multiple_choice", "fill_blank", "true_false", etc.
    private Double timeSpentSeconds;


}
