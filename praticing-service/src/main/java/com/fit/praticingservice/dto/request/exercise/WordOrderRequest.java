package com.fit.praticingservice.dto.request.exercise;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WordOrderRequest {
    private Long sentenceId;
    private List<String> userAnswer;
}
