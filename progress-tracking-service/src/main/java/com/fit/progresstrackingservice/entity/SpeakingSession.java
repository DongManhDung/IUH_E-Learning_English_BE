package com.fit.progresstrackingservice.entity;

import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

import java.time.LocalDateTime;

@Data
@DynamoDbBean
public class SpeakingSession {
    private Long id;
    private Long userId;
    private Long topicId;
    private Long dialogueId;
    private String status;
    private String difficulty;
    private Boolean isCompleted;
    private Double pronunciationScore;
    private LocalDateTime startTime;
    private LocalDateTime completedAt;
    private LocalDateTime endTime;
    private ResultDialogueSpeaking resultDialogueSpeaking;
    public SpeakingSession() {
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbSortKey
    @DynamoDbAttribute("userId")
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    
}
