package com.fit.progresstrackingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO để truyền thông tin session writing qua API
 * Chứa thông tin về kết quả đánh giá bài viết
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WritingSessionDTO {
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

}