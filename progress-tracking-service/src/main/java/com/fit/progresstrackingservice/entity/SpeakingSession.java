package com.fit.progresstrackingservice.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

import java.time.LocalDateTime;

@DynamoDbBean
public class SpeakingSession {
    private Long id;
    private String userId;
    private String partId;
    private String transcipt;
    private double pronunciationScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SpeakingSession() {
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbAttribute("userId")
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    @DynamoDbAttribute("partId")
    public String getPartId() { return partId; }
    public void setPartId(String partId) { this.partId = partId; }

    @DynamoDbAttribute("transcipt")
    public String getTranscipt() { return transcipt; }
    public void setTranscipt(String transcipt) { this.transcipt = transcipt; }

    @DynamoDbAttribute("pronunciationScore")
    public double getPronunciationScore() { return pronunciationScore; }
    public void setPronunciationScore(double pronunciationScore) { this.pronunciationScore = pronunciationScore; }

    @DynamoDbAttribute("createdAt")
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @DynamoDbAttribute("updatedAt")
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "SpeakingSession{" +
                "userId='" + userId + '\'' +
                ", partId='" + partId + '\'' +
                ", transcipt='" + transcipt + '\'' +
                ", pronunciationScore=" + pronunciationScore +
                '}';
    }
}
