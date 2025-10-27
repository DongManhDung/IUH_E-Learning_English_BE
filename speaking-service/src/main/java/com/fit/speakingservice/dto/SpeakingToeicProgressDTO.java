package com.fit.speakingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fit.speakingservice.constant.QuestionType;
import com.fit.speakingservice.dto.response.ResultDialogueDTO;
import com.fit.speakingservice.dto.response.SpeakingEvaluationResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SpeakingToeicProgressDTO {
    private String userId;
    private Long questionId;
    private QuestionType questionType;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime completedAt;
    private SpeakingEvaluationResponse resultDiagues;

}
