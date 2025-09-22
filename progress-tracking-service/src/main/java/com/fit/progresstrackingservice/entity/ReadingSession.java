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
    private Long id;
    private Long userId;
    private Long testId;
    private Long sectionId;
    private Long itemId; // Main field, not deprecated
    private Long questionId; // Thêm questionId để track câu hỏi cụ thể
    private String sectionType; // "part1", "part2", "part3", "part4", "part5", "part6", "part7"
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracy;
    private Integer completionPercentage;
    private Long timeSpentSeconds;
    private String difficulty;
    private Boolean isCompleted;
    private List<UserAnswerReading> answers;

    // Additional fields for full compatibility with JSON message
    private Long timeSpent; // Duplicate of timeSpentSeconds for compatibility
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private LocalDateTime completedAt; // Same as endTime for compatibility

    public ReadingSession() {
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("UserId")
    public Long getUserId() {
        return userId; 
    }
    public void setUserId(Long userId) {
        this.userId = userId; 
    }



}
