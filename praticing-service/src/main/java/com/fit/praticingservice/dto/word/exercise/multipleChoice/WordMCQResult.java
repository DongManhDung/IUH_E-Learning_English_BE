package com.fit.praticingservice.dto.word.exercise.multipleChoice;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WordMCQResult {
    private Long wordId;
    private boolean isCorrect;
    private String correctAnswer;
}
