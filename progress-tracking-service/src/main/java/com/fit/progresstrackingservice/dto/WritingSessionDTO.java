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
    private Long userId;
    private Long writingId;
    private String writingType; // essay, email, story, report...
    private String topic; // chủ đề bài viết
    private Integer wordCount; // số từ trong bài viết
    private Long timeSpent; // thời gian viết (giây)
    
    // Điểm số từ AI evaluation
    private Double grammarScore;
    private Double vocabularyScore;
    private Double organizationScore;
    private Double overallScore;
    
    private String status; // STARTED, SUBMITTED, EVALUATED, COMPLETED
    private Boolean isCompleted;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime submittedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime evaluatedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime completedAt;
    
    // Feedback từ AI (không trả về nội dung bài viết gốc để bảo mật)
    private String feedback;
}