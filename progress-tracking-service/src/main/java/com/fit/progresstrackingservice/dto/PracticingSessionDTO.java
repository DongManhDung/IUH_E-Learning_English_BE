package com.fit.progresstrackingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO để truyền thông tin session practicing qua API
 * Chứa thông tin về kết quả luyện tập từ vựng, ngữ pháp, câu, video
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PracticingSessionDTO {
    private Long id;
    private Long userId;
    private String activityType; // "word", "grammar", "sentence", "video"
    private Long activityId; // ID của activity
    private String exerciseType; // "multiple_choice", "scramble", "matching", "fill_blank"
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime endTime;
    
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Double accuracy; // percentage (0-100)
    private Integer completionPercentage; // percentage (0-100)
    private Long timeSpentSeconds;
    private String difficulty; // "easy", "medium", "hard"
    private Boolean isCompleted;
    private List<AnswerPractingDTO> answerPractingList= new ArrayList<>();
}