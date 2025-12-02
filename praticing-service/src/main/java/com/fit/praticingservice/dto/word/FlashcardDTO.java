package com.fit.praticingservice.dto.word;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FlashcardDTO {
    private Long id;
    private String word;
    private String partOfSpeech;
    private String partOfSpeechVn;
    private String meaning;
    private String exampleEng;
    private String exampleVn;
}
