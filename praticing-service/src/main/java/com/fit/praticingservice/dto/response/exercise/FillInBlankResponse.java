package com.fit.praticingservice.dto.response.exercise;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FillInBlankResponse {
    private boolean correct;
    private String originalSentence;
    private String vietnameseTranslation;
}
