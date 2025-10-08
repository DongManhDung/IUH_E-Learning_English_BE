package com.fit.listeningservice.dto;

import com.fit.listeningservice.constant.QuestionLevel;
import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class QuestionDTO {
    private Long id;
    private String questionText;
    private String audioUrl;
    private String imageUrl;
    private QuestionLevel questionLevel;
    private List<String> choices;
    private String correctAnswer;
    private String explanation;
    private String transcript;
    private String translation;
    private String part;
}
