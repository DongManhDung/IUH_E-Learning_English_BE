package com.fit.listeningservice.dto.quizDTO.response;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class QuizAnswerResponse {
    private boolean correct;
    private String chosenAnswer;
    private String correctAnswer;
    private String transcript;
    private String translation;
}
