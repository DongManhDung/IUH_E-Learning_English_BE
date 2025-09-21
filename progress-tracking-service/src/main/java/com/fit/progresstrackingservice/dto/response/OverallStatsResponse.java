package com.fit.progresstrackingservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Response chứa thống kê tổng quan của user
 * Cung cấp overview về tiến độ học tập across tất cả skills
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OverallStatsResponse {
    
    // Thống kê tổng quan
    private Long totalStudyTimeSeconds; // tổng thời gian học
    private Long totalSessionsCompleted; // tổng số session đã hoàn thành
    private Double overallAccuracy; // độ chính xác trung bình tất cả skills
    
    // Thống kê theo từng skill
    private SkillStats listeningStats;
    private SkillStats speakingStats;
    private SkillStats writingStats;
    private SkillStats readingStats;
    private SkillStats practicingStats;
    
    // Xu hướng cải thiện (positive = improvement, negative = decline)
    private Double improvementTrend;
    
    // Streak học tập (số ngày học liên tục)
    private Integer currentStreak;
    private Integer longestStreak;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillStats {
        private Long sessionsCompleted;
        private Long totalTimeSeconds;
        private Double averageScore;
        private Double highestScore;
        private Double improvementRate; // tỉ lệ cải thiện (%)
        private String strongestArea; // điểm mạnh nhất trong skill này
        private String weakestArea; // điểm yếu nhất cần cải thiện
    }
}