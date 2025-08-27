package com.fit.praticingservice.dto.word.exercise.scrambleWord;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ScrambleWordResult {
    private boolean correct;
    private String correctAnswer;
    private String meaning;
}
