package com.fit.praticingservice.dto.progress;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompletedActivityRequest {

    private String userId;
    

    private String activityType; // "word", "grammar", "sentence", "video"
    

    private Long activityId; // ID của word/grammar/sentence/video
    

    private String exerciseType; // "multiple_choice", "scramble", "matching", "fill_blank", etc.
}
