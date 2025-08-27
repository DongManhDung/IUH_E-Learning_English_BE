package com.fit.praticingservice.dto.word.exercise.matching;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WordMatchingQuiz {
    private List<String> englishWords;
    private List<String> vietnameseMeanings;
}
