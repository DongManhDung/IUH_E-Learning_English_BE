package com.fit.praticingservice.dto.response.exercise;

import lombok.*;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Data
public class MultipleChoiceResponse {
    private String question;
    private String selectedAnswer;
    private boolean isCorrect;
    private String correctAnswer;
}
