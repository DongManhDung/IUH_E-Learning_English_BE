package com.fit.progresstrackingservice.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

@DynamoDbBean
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReadingSession {
    private String userId;
    private String sessionId;
    private String testId;
    private String sectionId;
    private String questionId;
    private String itemId;
    private String sectionType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracy;
    private Integer completionPercentage;
    private Long timeSpentSeconds;
    private Long timeSpent; // Additional field for compatibility
    private String difficulty;
    private Boolean isCompleted;
    private String status; // NEW: STARTED, COMPLETED, etc.
    private LocalDateTime completedAt; // NEW: completion timestamp
    private List<Answer> answers; // Changed from userAnswers to structured Answer objects
    private List<String> userAnswers; // Keep for backward compatibility
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ReadingSession() {
    }

    public ReadingSession(Long timeSpent, String userId, String sessionId, String testId, String sectionId, String questionId, String itemId, String sectionType, LocalDateTime startTime, LocalDateTime endTime, Integer totalQuestions, Integer correctAnswers, Double accuracy, Integer completionPercentage, Long timeSpentSeconds, String difficulty, Boolean isCompleted, String status, LocalDateTime completedAt, List<Answer> answers, List<String> userAnswers, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.timeSpent = timeSpent;
        this.userId = userId;
        this.sessionId = sessionId;
        this.testId = testId;
        this.sectionId = sectionId;
        this.questionId = questionId;
        this.itemId = itemId;
        this.sectionType = sectionType;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.accuracy = accuracy;
        this.completionPercentage = completionPercentage;
        this.timeSpentSeconds = timeSpentSeconds;
        this.difficulty = difficulty;
        this.isCompleted = isCompleted;
        this.status = status;
        this.completedAt = completedAt;
        this.answers = answers;
        this.userAnswers = userAnswers;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    @DynamoDbAttribute("sectionId")
    public String getSectionId() { 
        return sectionId; 
    }
    public void setSectionId(String sectionId) { 
        this.sectionId = sectionId; 
    }

    @DynamoDbAttribute("questionId")
    public String getQuestionId() { 
        return questionId; 
    }
    public void setQuestionId(String questionId) { 
        this.questionId = questionId; 
    }

    @DynamoDbAttribute("itemId")
    public String getItemId() { 
        return itemId; 
    }
    public void setItemId(String itemId) { 
        this.itemId = itemId; 
    }

    @DynamoDbAttribute("sectionType")
    public String getSectionType() { 
        return sectionType; 
    }
    public void setSectionType(String sectionType) { 
        this.sectionType = sectionType; 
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

    @DynamoDbAttribute("timeSpent")
    public Long getTimeSpent() { 
        return timeSpent; 
    }
    public void setTimeSpent(Long timeSpent) { 
        this.timeSpent = timeSpent; 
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

    @DynamoDbAttribute("status")
    public String getStatus() { 
        return status; 
    }
    public void setStatus(String status) { 
        this.status = status; 
    }

    @DynamoDbAttribute("completedAt")
    public LocalDateTime getCompletedAt() { 
        return completedAt; 
    }
    public void setCompletedAt(LocalDateTime completedAt) { 
        this.completedAt = completedAt; 
    }

    @DynamoDbAttribute("answers")
    public List<Answer> getAnswers() { 
        return answers; 
    }
    public void setAnswers(List<Answer> answers) { 
        this.answers = answers; 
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
        return "ReadingSession{" +
                "userId='" + userId + '\'' +
                ", sessionId='" + sessionId + '\'' +
                ", testId='" + testId + '\'' +
                ", sectionId='" + sectionId + '\'' +
                ", questionId='" + questionId + '\'' +
                ", itemId='" + itemId + '\'' +
                ", sectionType='" + sectionType + '\'' +
                ", accuracy=" + accuracy +
                ", isCompleted=" + isCompleted +
                ", status='" + status + '\'' +
                ", totalQuestions=" + totalQuestions +
                ", correctAnswers=" + correctAnswers +
                ", timeSpentSeconds=" + timeSpentSeconds +
                ", answersCount=" + (answers != null ? answers.size() : 0) +
                '}';
    }
}
