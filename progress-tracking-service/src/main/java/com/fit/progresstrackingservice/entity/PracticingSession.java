package com.fit.progresstrackingservice.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.LocalDateTime;
import java.util.List;

@DynamoDbBean
public class PracticingSession {
    private String userId;
    
    private String activityType;
    private String activityId;
    private String exerciseType;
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
 
    public PracticingSession() {
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("userId")
    public String getUserId() { 
        return userId; 
    }
    public void setUserId(String userId) { 
        this.userId = userId; 
    }



    @DynamoDbAttribute("activityType")
    public String getActivityType() { 
        return activityType; 
    }
    public void setActivityType(String activityType) { 
        this.activityType = activityType; 
    }

    @DynamoDbAttribute("activityId")
    public String getActivityId() { 
        return activityId; 
    }
    public void setActivityId(String activityId) { 
        this.activityId = activityId; 
    }

    @DynamoDbAttribute("exerciseType")
    public String getExerciseType() { 
        return exerciseType; 
    }
    public void setExerciseType(String exerciseType) { 
        this.exerciseType = exerciseType; 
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



    @Override
    public String toString() {
        return "PracticingSession{" +
                "userId='" + userId + '\'' +
                ", activityType='" + activityType + '\'' +
                ", activityId='" + activityId + '\'' +
                ", exerciseType='" + exerciseType + '\'' +
                ", accuracy=" + accuracy +
                ", isCompleted=" + isCompleted +
                '}';
    }
}

