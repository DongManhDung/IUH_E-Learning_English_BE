package com.fit.praticingservice.dto.word.exercise.multipleChoice;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WordMCQQuestion {
    private Long wordId;
    private String questionText;
    private List<String> options;
    private boolean engToVie; // true: English to Vietnamese, false: Vietnamese to English
}
