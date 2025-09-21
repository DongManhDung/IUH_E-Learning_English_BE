package com.fit.progresstrackingservice.entity;

import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Data
@DynamoDbBean
public class UserPracticeAnswer {
    private Long activityId;
    private Integer questionNumber;
    private String questionText;
    private String userAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
    private String questionType; // "multiple_choice", "fill_blank", "true_false", etc.
    private Double timeSpentSeconds;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("activityId")

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }
}
