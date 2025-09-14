package com.fit.progresstrackingservice.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.LocalDateTime;
import java.util.List;

@DynamoDbBean
public class ListeningSession {
    private String userId;
    private String sessionId;
    private String testId;
    private String conversationId;
    private String conversationName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracy;
    private Integer completionPercentage;
    private Long timeSpentSeconds;
    private String difficulty;
    private Boolean isCompleted;
    private List<String> userAnswers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ListeningSession() {
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("userId")
    public String getUserId() { 
        return userId; 
    }
    public void setUserId(String userId) { 
        this.userId = userId; 
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("sessionId")
    public String getSessionId() { 
        return sessionId; 
    }
    public void setSessionId(String sessionId) { 
        this.sessionId = sessionId; 
    }

    @DynamoDbAttribute("testId")
    public String getTestId() { 
        return testId; 
    }
    public void setTestId(String testId) { 
        this.testId = testId; 
    }

    @DynamoDbAttribute("conversationId")
    public String getConversationId() { 
        return conversationId; 
    }
    public void setConversationId(String conversationId) { 
        this.conversationId = conversationId; 
    }

    @DynamoDbAttribute("conversationName")
    public String getConversationName() { 
        return conversationName; 
    }
    public void setConversationName(String conversationName) { 
        this.conversationName = conversationName; 
    }

    @DynamoDbAttribute("startTime")
    public LocalDateTime getStartTime() { 
        return startTime; 
    }
    public void setStartTime(LocalDateTime startTime) { 
        this.startTime = startTime; 
    }

    @DynamoDbAttribute("endTime")
    public LocalDateTime getEndTime() { 
        return endTime; 
    }
    public void setEndTime(LocalDateTime endTime) { 
        this.endTime = endTime; 
    }

    @DynamoDbAttribute("totalQuestions")
    public Integer getTotalQuestions() { 
        return totalQuestions; 
    }
    public void setTotalQuestions(Integer totalQuestions) { 
        this.totalQuestions = totalQuestions; 
    }

    @DynamoDbAttribute("correctAnswers")
    public Integer getCorrectAnswers() { 
        return correctAnswers; 
    }
    public void setCorrectAnswers(Integer correctAnswers) { 
        this.correctAnswers = correctAnswers; 
    }

    @DynamoDbAttribute("accuracy")
    public Double getAccuracy() { 
        return accuracy; 
    }
    public void setAccuracy(Double accuracy) { 
        this.accuracy = accuracy; 
    }

    @DynamoDbAttribute("completionPercentage")
    public Integer getCompletionPercentage() { 
        return completionPercentage; 
    }
    public void setCompletionPercentage(Integer completionPercentage) { 
        this.completionPercentage = completionPercentage; 
    }

    @DynamoDbAttribute("timeSpentSeconds")
    public Long getTimeSpentSeconds() { 
        return timeSpentSeconds; 
    }
    public void setTimeSpentSeconds(Long timeSpentSeconds) { 
        this.timeSpentSeconds = timeSpentSeconds; 
    }

    @DynamoDbAttribute("difficulty")
    public String getDifficulty() { 
        return difficulty; 
    }
    public void setDifficulty(String difficulty) { 
        this.difficulty = difficulty; 
    }

    @DynamoDbAttribute("isCompleted")
    public Boolean getCompleted() { 
        return isCompleted; 
    }
    public void setCompleted(Boolean completed) { 
        this.isCompleted = completed; 
    }

    @DynamoDbAttribute("userAnswers")
    public List<String> getUserAnswers() { 
        return userAnswers; 
    }
    public void setUserAnswers(List<String> userAnswers) { 
        this.userAnswers = userAnswers; 
    }

    @DynamoDbAttribute("createdAt")
    public LocalDateTime getCreatedAt() { 
        return createdAt; 
    }
    public void setCreatedAt(LocalDateTime createdAt) { 
        this.createdAt = createdAt; 
    }

    @DynamoDbAttribute("updatedAt")
    public LocalDateTime getUpdatedAt() { 
        return updatedAt; 
    }
    public void setUpdatedAt(LocalDateTime updatedAt) { 
        this.updatedAt = updatedAt; 
    }

    @Override
    public String toString() {
        return "ListeningSession{" +
                "userId='" + userId + '\'' +
                ", sessionId='" + sessionId + '\'' +
                ", testId='" + testId + '\'' +
                ", conversationId='" + conversationId + '\'' +
                ", conversationName='" + conversationName + '\'' +
                ", accuracy=" + accuracy +
                ", isCompleted=" + isCompleted +
                '}';
    }
}


