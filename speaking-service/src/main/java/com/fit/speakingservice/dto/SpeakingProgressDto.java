package com.fit.speakingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fit.speakingservice.dto.response.ResultDialogueDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SpeakingProgressDto {
    
    private String userId;
    private Long topicId;
    private Long dialogueId;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS") 
    private LocalDateTime endTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime completedAt;
    private String difficulty;
    private Boolean isCompleted;
    private ResultDialogueDTO resultDiagues;

    

    public SpeakingProgressDto(String userId, Long TopicId, Long dialogueId) {
        this.userId = userId;
        this.topicId = TopicId;
        this.dialogueId=dialogueId;
        this.status = "STARTED";
        this.startTime = LocalDateTime.now();
        this.isCompleted = false;


    }

    public void setCompleted() {
        this.isCompleted = true;
        this.status = "COMPLETED";
        this.endTime = LocalDateTime.now();
        this.completedAt = LocalDateTime.now();
    }


}