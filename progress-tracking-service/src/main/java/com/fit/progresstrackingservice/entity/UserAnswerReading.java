package com.fit.progresstrackingservice.entity;

import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@Data
@DynamoDbBean
public class UserAnswerReading {
    private Integer questionNumber;
    private String userAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
}
