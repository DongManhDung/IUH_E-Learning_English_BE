package com.fit.progresstrackingservice.entity;

import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

import java.time.LocalDateTime;
@Data
@DynamoDbBean
public class WritingSession {
    private Long id;
    private String userId;
    private Long writingId;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime completedAt;
    private LocalDateTime endTime;
    private String userContent; // Nội dung bài viết của user
    private Long timeSpentSeconds; // Thời gian viết (giây)

    // Kết quả đánh giá
    private Long grammaticalAccuracy; // Điểm ngữ pháp
    private String rewrittenContent; // Nội dung đã được sửa lỗi
    private String strengths; // Điểm mạnh
    private String weaknesses; // Điểm yếu
    private Double totalScore; // Tổng điểm
    private String commentEval; // Nhận xét đánh giá

    private Boolean isCompleted; // Đã hoàn thành chưa
    private Double completionPercentage; // Phần trăm hoàn thành

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbAttribute("userId")
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

}

