package com.fit.praticingservice.dto.response.exercise;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WordOrderCheckResponse {
    private boolean result;
    private List<String> userAnswer;
    private List<String> correctWords;
    private String question;
    private String correctAnswer;
    private String vietnameseTranslation;
}
