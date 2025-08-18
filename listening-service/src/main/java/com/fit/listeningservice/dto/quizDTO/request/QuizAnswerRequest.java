package com.fit.listeningservice.dto.quizDTO.request;

import lombok.*;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class QuizAnswerRequest {
    private Long questionId;
    private String chosenAnswer;
}
