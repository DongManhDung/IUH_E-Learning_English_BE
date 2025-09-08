package com.fit.progresstrackingservice.entity;


import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

import java.time.LocalDateTime;
import java.util.List;

@DynamoDbBean
public class ReadingSession {
    private Long id;
    private String userId;
    private double itemId;
    private double sectionId;
    private String status;
    private String transcipt;
    private double score;
    private List<String> userAnswers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ReadingSession() {
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbAttribute("userId")
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    @DynamoDbAttribute("itemId")
    public double getItemId() { return itemId; }
    public void setItemId(double itemId) { this.itemId = itemId; }

    @DynamoDbAttribute("sectionId")
    public double getSectionId() { return sectionId; }
    public void setSectionId(double sectionId) { this.sectionId = sectionId; }

    @DynamoDbAttribute("status")
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @DynamoDbAttribute("transcipt")
    public String getTranscipt() { return transcipt; }
    public void setTranscipt(String transcipt) { this.transcipt = transcipt; }

    @DynamoDbAttribute("score")
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    @DynamoDbAttribute("userAnswers")
    public List<String> getUserAnswers() { return userAnswers; }
    public void setUserAnswers(List<String> userAnswers) { this.userAnswers = userAnswers; }

    @DynamoDbAttribute("createdAt")
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @DynamoDbAttribute("updatedAt")
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "ReadingSession{" +
                "userId='" + userId + '\'' +
                ", itemId=" + itemId +
                ", sectionId=" + sectionId +
                ", status='" + status + '\'' +
                ", transcipt='" + transcipt + '\'' +
                ", score=" + score +
                '}';
    }
}
