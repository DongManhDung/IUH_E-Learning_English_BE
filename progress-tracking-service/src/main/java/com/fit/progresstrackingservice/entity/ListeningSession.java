package com.fit.progresstrackingservice.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.LocalDateTime;
import java.util.List;
@Data
@DynamoDbBean
public class ListeningSession {
    private Long Id;
    private Long userId;s
    private Long conversationId;
    private Long testId;
    private String partName;
    private String testTitle;
    private Double score;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracyPercent;
    private Long timeSpent; // in seconds
//    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
//    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime completedAt;
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private String transcript;

    public ListeningSession() {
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
    @DynamoDbAttribute("userId")
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}


