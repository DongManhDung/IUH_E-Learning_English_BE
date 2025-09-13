package com.fit.speakingservice.dto;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DialogueDTO {
    private String questionText;
    private String questionAudioUrl;
    private String answerText;
    private String answerAudioUrl;
}
