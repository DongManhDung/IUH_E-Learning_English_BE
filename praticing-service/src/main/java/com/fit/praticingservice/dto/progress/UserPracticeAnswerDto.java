package com.fit.praticingservice.dto.progress;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPracticeAnswerDto {
    private Integer questionNumber;
    private String questionText;
    private String userAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
    private String questionType; // "multiple_choice", "fill_blank", "true_false", etc.
    private Double timeSpentSeconds;
}