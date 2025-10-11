package com.fit.writingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WritingProgressDto {
    
    private String userId;
    private Long writingId;
    private String status; // STARTED, IN_PROGRESS, SUBMITTED, EVALUATED, COMPLETED
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime completedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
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
    
    // Constructor cho việc bắt đầu writing
    public WritingProgressDto(String userId, Long writingId ) {
        this.userId = userId;
        this.writingId = writingId;
        this.status = "STARTED";
        this.startTime = LocalDateTime.now();
        this.isCompleted = false;
        this.completionPercentage = 0.0;
        this.totalScore = 0.0;
        this.grammaticalAccuracy = 0L;

        this.timeSpentSeconds = 0L;
    }

    
    public void setCompleted() {
        this.isCompleted = true;
        this.status = "COMPLETED";
        this.endTime = LocalDateTime.now();
        this.completedAt = LocalDateTime.now();

    }
    
    public void setInProgress() {
        this.status = "IN_PROGRESS";

    }
    
    public void setSubmitted() {
        this.status = "SUBMITTED";
        this.endTime = LocalDateTime.now();

    }
    
    public void setEvaluated() {
        this.status = "EVALUATED";

    }
}