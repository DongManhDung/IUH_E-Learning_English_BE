package com.fit.readingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAnswerDto {
    private Integer questionNumber;
    private String userAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
}