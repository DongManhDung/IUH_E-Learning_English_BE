package com.fit.progresstrackingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO để truyền thông tin session speaking qua API
 * Chứa thông tin về tiến độ luyện nói và kết quả đánh giá
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpeakingSessionDTO {
    private Long id;
    private Long userId;
    private Long topicId;
    private Long dialogueId;
    private String status; // STARTED, COMPLETED
    private Double accuracyPercent; // độ chính xác phát âm
    private String difficulty; // easy, medium, hard
    private Boolean isCompleted;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime completedAt;
    
    // Thông tin feedback từ AI (không hiển thị chi tiết transcript)
    private String feedback;
}