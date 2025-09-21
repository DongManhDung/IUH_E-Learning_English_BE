package com.fit.progresstrackingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO để truyền thông tin session reading qua API
 * Chứa thông tin về kết quả đọc hiểu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadingSessionDTO {
    private Long id;
    private Long userId;
    private Long passageId;
    private String title; // tiêu đề bài đọc
    private String genre; // thể loại: news, story, academic...
    private String difficulty; // easy, medium, hard
    private Integer wordCount; // số từ trong passage
    private Long timeSpent; // thời gian đọc (giây)
    private Double readingSpeed; // words per minute
    
    // Kết quả comprehension questions
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracyPercent;
    private Double comprehensionScore;
    
    private String status; // STARTED, COMPLETED
    private Boolean isCompleted;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime completedAt;
    
    // Thông tin phản hồi (không trả về nội dung passage để tiết kiệm bandwidth)
    private String feedback;
}