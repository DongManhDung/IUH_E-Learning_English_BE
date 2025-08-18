package com.fit.readingservice.dto.quiz.request;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AnswerResponseDTO {
    private boolean isCorrect;
    private String correctAnswer;
    private String explanation;
}
