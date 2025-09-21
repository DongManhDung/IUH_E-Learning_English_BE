package com.fit.progresstrackingservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

/**
 * Response chứa thông tin daily goal của user
 * Theo dõi mục tiêu học tập hàng ngày và tiến độ hoàn thành
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyGoalResponse {
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    
    // Mục tiêu thời gian học (phút)
    private Integer studyTimeGoalMinutes;
    private Integer studyTimeCompletedMinutes;
    private Double studyTimeCompletionRate; // % hoàn thành mục tiêu thời gian
    
    // Mục tiêu số session
    private Integer sessionGoal;
    private Integer sessionCompleted;
    private Double sessionCompletionRate; // % hoàn thành mục tiêu session
    
    // Mục tiêu accuracy
    private Double accuracyGoal; // % accuracy target
    private Double currentAccuracy; // % accuracy hiện tại
    
    // Trạng thái hoàn thành mục tiêu
    private Boolean isGoalAchieved; // đã đạt tất cả mục tiêu?
    private Double overallCompletionRate; // tỉ lệ hoàn thành tổng thể
    
    // Chi tiết theo từng skill
    private Map<String, SkillGoalProgress> skillProgress;
    
    // Thông tin khuyến khích
    private String motivationalMessage;
    private String nextRecommendation; // gợi ý activity tiếp theo
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillGoalProgress {
        private String skillName; // listening, speaking, writing, reading, practicing
        private Integer targetMinutes; // mục tiêu thời gian cho skill này
        private Integer completedMinutes; // thời gian đã học
        private Double completionRate; // % hoàn thành
        private Boolean isCompleted; // đã hoàn thành mục tiêu skill này?
    }
}