package com.fit.progresstrackingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO để truyền thông tin session listening qua API
 * Dùng để ẩn thông tin nhạy cảm và format dữ liệu phù hợp cho frontend
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListeningSessionDTO {
    private Long id;
    private Long userId;
    private Long conversationId;
    private Long testId;
    private String partName;
    private String testTitle;
    private Double score;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracyPercent;
    private Long timeSpent; // thời gian học tính bằng giây
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime completedAt;
    
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private String transcript; // bản transcript của audio (nếu có)
}