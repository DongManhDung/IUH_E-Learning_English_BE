package com.fit.praticingservice.dto.request.exercise;

import lombok.*;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TranslationCheckRequest {
    private Long sentenceId;
    private String userAnswer;
    // "eng_to_vie" hoặc "vie_to_eng" để xác định hướng dịch
    private String direction;
}
