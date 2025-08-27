package com.fit.praticingservice.dto.request;

import com.fit.praticingservice.constant.PartOfSpeech;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WordRequest {
    private String name;
    private PartOfSpeech partOfSpeech;
    private String partOfSpeechVnTranslation;
    private String meaning;
    private String exampleEng;
    private String exampleVn;
}
