package com.fit.speakingservice.dto.request;

import com.fit.speakingservice.constant.Level;
import com.fit.speakingservice.constant.QuestionType;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SpeakingEvaluationRequest {
    private QuestionType questionType;
    private String questionContent;
    private String imageUrl;
    private Level questionLevel;
    private MultipartFile voiceFile;
}
