package com.fit.listeningservice.dto.quizDTO;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class QuizQuestionDTO {
    private Long questionId;
    private String part;
    private String conversationName;
    private String questionText;
    private String audioUrl;
    private String imageUrl;
    private List<String> options;
}
