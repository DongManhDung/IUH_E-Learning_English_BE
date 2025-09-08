package com.fit.progresstrackingservice.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import java.time.LocalDateTime;

@DynamoDbBean
public class ListeningSession {
    private Long id;
    private String userId;
    private Long conversationId;
    private Long testId;
    private String status;
    private double accuracyPercent;
    private String transcript;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;


    public ListeningSession() {
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbAttribute("userId")
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    @DynamoDbAttribute("conversationId")
    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }

    @DynamoDbAttribute("testId")
    public Long getTestId() { return testId; }
    public void setTestId(Long testId) { this.testId = testId; }

    @DynamoDbAttribute("status")
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @DynamoDbAttribute("accuracyPercent")
    public double getAccuracyPercent() { return accuracyPercent; }
    public void setAccuracyPercent(double accuracyPercent) { this.accuracyPercent = accuracyPercent; }

    @DynamoDbAttribute("transcript")
    public String getTranscript() { return transcript; }
    public void setTranscript(String transcript) { this.transcript = transcript; }

    @DynamoDbAttribute("createAt")
    public LocalDateTime getCreateAt() { return createAt; }
    public void setCreateAt(LocalDateTime createAt) { this.createAt = createAt; }

    @DynamoDbAttribute("updateAt")
    public LocalDateTime getUpdateAt() { return updateAt; }
    public void setUpdateAt(LocalDateTime updateAt) { this.updateAt = updateAt; }

    @Override
    public String toString() {
        return "ListeningSession{" +
                "conversationId=" + conversationId +
                ", userId='" + userId + '\'' +
                ", testId=" + testId +
                ", status='" + status + '\'' +
                ", accuracyPercent=" + accuracyPercent +
                ", transcript='" + transcript + '\'' +
                '}';
    }
}
