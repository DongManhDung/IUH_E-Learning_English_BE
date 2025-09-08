package com.fit.progresstrackingservice.entity;

import lombok.Builder;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@DynamoDbBean
public class UserProgress {
    private Long id;
    private Long userId;
    private Long completedExercises;
    private double totalExercises;
    private double progressPercent;
    private List<LocalDateTime> studyDates;
    private Long currentStreak;
    private LocalDateTime lastActiveDate;

    public UserProgress(Long id) {
        this.id = id;
    }

    public UserProgress() {
    }
    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    @DynamoDbSecondaryPartitionKey(indexNames = "userId-index")
    @DynamoDbAttribute("userId")
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
    @DynamoDbAttribute("completedExercises")
    public Long getCompletedExercises() {
        return completedExercises;
    }

    public void setCompletedExercises(Long completedExercises) {
        this.completedExercises = completedExercises;
    }


    @DynamoDbAttribute("totalExercises")
    public double getTotalExercises() {
        return totalExercises;
    }

    public void setTotalExercises(double totalExercises) {
        this.totalExercises = totalExercises;
    }

    @DynamoDbAttribute("progressPercent")
    public double getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(double progressPercent) {
        this.progressPercent = progressPercent;
    }

    @DynamoDbAttribute("studyDates")
    public List<LocalDateTime> getStudyDates() {
        return studyDates;
    }

    public void setStudyDates(List<LocalDateTime> studyDates) {
        this.studyDates = studyDates;
    }

    @DynamoDbAttribute("currentStreak")
    public Long getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(Long currentStreak) {
        this.currentStreak = currentStreak;
    }

    @DynamoDbAttribute("lastActiveDate")
    public LocalDateTime getLastActiveDate() {
        return lastActiveDate;
    }

    public void setLastActiveDate(LocalDateTime lastActiveDate) {
        this.lastActiveDate = lastActiveDate;
    }

    @Override
    public String toString() {
        return "UserProgress{" +
                "userId=" + userId +
                ", completedExercises=" + completedExercises +
                ", totalExercises=" + totalExercises +
                ", progressPercent=" + progressPercent +
                ", studyDates=" + studyDates +
                '}';
    }
}
