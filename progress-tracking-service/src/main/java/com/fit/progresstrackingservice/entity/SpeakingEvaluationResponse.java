package com.fit.progresstrackingservice.entity;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Data
@DynamoDbBean
public class SpeakingEvaluationResponse {

    private String transcript;
    private double pronunciationScore;
    private double contentScore;
    private double grammarScore;
    private double overallScore;
    private String feedback;


}
