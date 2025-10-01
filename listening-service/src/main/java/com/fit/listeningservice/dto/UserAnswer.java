package com.fit.listeningservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAnswer {
    private Long questionId;
    private String userAnswer;
    private String correctAnswer;
    private boolean isCorrect;
    private Long conversationId;
    private String questionText;
}