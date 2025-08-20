package com.fit.listeningservice.dto.quizDTO.request;

import com.fit.listeningservice.constant.QuestionLevel;
import lombok.*;

import java.util.List;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class QuestionUpdateRequest {
    private String questionText;
    private String audioUrl;
    private String imageUrl;
    private QuestionLevel questionLevel;
    private List<String> choices;
    private String correctAnswer;
    private String explanation;
    private String transcript;
    private String translation;
    private Long conversationId;
}
