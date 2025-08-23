package com.fit.praticingservice.dto.response.exercise;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class WordOrderHintResponse {
    private List<Map<String, Object>> hintedWords;
    private List<String> remainingShuffledWords;
    private List<String> userAnswer;
}

