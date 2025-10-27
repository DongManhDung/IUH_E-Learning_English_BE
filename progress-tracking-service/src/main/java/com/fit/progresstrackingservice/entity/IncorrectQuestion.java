package com.fit.progresstrackingservice.entity;


import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Data
@DynamoDbBean
public class IncorrectQuestion {
    private Long questionId; // id câu sai
    private String selectedAnswer; // đáp án user đã chọn (sai)

    @DynamoDbPartitionKey
    @DynamoDbAttribute("questionId")
    public Long getQuestionId() {
        return questionId;
    }
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
}
