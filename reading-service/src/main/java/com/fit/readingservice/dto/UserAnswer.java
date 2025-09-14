package com.fit.readingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAnswer {
    private Long questionId;
    private String selectedAnswer;
    private String correctAnswer;
    private boolean isCorrect;



}