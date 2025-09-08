package com.fit.progresstrackingservice.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

@DynamoDbBean
public class DailyGoal {
    private Long id;
    private String userId;
    private double targetMinutes;
    private double completedMinutes;
    private  boolean achieved;

    public DailyGoal() {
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
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @DynamoDbAttribute("targetMinutes")
    public double getTargetMinutes() {
        return targetMinutes;
    }

    public void setTargetMinutes(double targetMinutes) {
        this.targetMinutes = targetMinutes;
    }

    @DynamoDbAttribute("completedMinutes")
    public double getCompletedMinutes() {
        return completedMinutes;
    }

    public void setCompletedMinutes(double completedMinutes) {
        this.completedMinutes = completedMinutes;
    }

    @DynamoDbAttribute("achieved")
    public boolean isAchieved() {
        return achieved;
    }

    public void setAchieved(boolean achieved) {
        this.achieved = achieved;
    }

    @Override
    public String toString() {
        return "DailyGoal{" +
                "targetMinutes=" + targetMinutes +
                ", userId='" + userId + '\'' +
                ", completedMinutes=" + completedMinutes +
                ", achieved=" + achieved +
                '}';
    }
}
