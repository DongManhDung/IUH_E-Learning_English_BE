package com.fit.progresstrackingservice.entity;

import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

@Data
@DynamoDbBean
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReadingSession {
    private Long Id;
    private String userId;
    private String sessionId;
    private String testId;
    private String sectionId;
    private String questionId;
    private String itemId;
    private String sectionType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracy;
    private Integer completionPercentage;
    private Long timeSpentSeconds;
    private Long timeSpent; // Additional field for compatibility
    private String difficulty;
    private Boolean isCompleted;
    private String status; // NEW: STARTED, COMPLETED, etc.
    private LocalDateTime completedAt; // NEW: completion timestamp
    private List<Answer> answers; // Changed from userAnswers to structured Answer objects
    private List<String> userAnswers; // Keep for backward compatibility
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ReadingSession() {
    }


    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() {
        return Id;
    }
    public void setId(Long id) {
        Id = id;
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("UserId")
    public String getUserId() { 
        return userId; 
    }
    public void setUserId(String userId) { 
        this.userId = userId; 
    }
    @DynamoDbTypeConverted(JsonConverter.class)
    public List<Answer> getAnswers() { return answers; }


}
