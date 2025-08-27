package com.fit.praticingservice.dto.word.exercise.matching;

import lombok.*;

import java.util.Map;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WordMatchingResult {
    private Map<String, Boolean> results;
    private int correctCount;
    private int wrongCount;
    private int total;

    public WordMatchingResult(Map<String, Boolean> results) {
        this.results = results;
        this.total = results.size();
        this.correctCount = (int) results.values().stream().filter(b -> b).count();
        this.wrongCount = total - correctCount;
    }
}
