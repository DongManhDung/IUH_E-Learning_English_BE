package com.fit.progresstrackingservice.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.LocalDateTime;
import java.util.List;
@Data
@DynamoDbBean
public class PracticingSession {
    private Long Id;
    private String userId;
    private String activityType; // "word", "grammar", "sentence", "video"
    private Long activityId; // ID của word/grammar/sentence/video
    private String exerciseType; // "multiple_choice", "scramble", "matching", "fill_blank", etc.
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime endTime;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracy; // percentage (0-100)
    private Integer completionPercentage; // percentage (0-100)
    private Long timeSpentSeconds;
    private String difficulty; // "easy", "medium", "hard"
    private List<UserPracticeAnswer> answers;
    private Boolean isCompleted=false;
 
    public PracticingSession() {
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }
}

