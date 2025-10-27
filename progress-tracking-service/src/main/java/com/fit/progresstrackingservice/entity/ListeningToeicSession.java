package com.fit.progresstrackingservice.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.time.LocalDateTime;
import java.util.List;

@Data
@DynamoDbBean
public class ListeningToeicSession {
    private Long Id;
    private String userId;
    private String partName;
    private Double score;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Integer completionPercentage;
    private Long timeSpent; // in seconds
//    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
//    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime completedAt;
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private Integer wrongCount = 0;
   private List<IncorrectQuestion> incorrectQuestions;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

}
