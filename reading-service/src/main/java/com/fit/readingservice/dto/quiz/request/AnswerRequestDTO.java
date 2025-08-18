package com.fit.readingservice.dto.quiz.request;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AnswerRequestDTO {
    private Long questionId;
    private String selectedAnswer;
}
