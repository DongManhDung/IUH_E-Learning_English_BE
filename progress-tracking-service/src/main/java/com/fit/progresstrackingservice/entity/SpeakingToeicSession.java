package com.fit.progresstrackingservice.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fit.progresstrackingservice.constant.QuestionType;
import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.time.LocalDateTime;

@Data
@DynamoDbBean
public class SpeakingToeicSession {
    private Long Id;
    private String userId;
    private Long questionId;
    private QuestionType questionType;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime completedAt;
    private SpeakingEvaluationResponse resultDiagues;
    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }
}
