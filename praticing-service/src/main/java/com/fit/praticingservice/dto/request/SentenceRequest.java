package com.fit.praticingservice.dto.request;

import com.fit.praticingservice.constant.Level;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SentenceRequest {
    private String englishSentence;
    private String vietnameseTranslation;
    private Level level;
}
