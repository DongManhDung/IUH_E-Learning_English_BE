package com.fit.progresstrackingservice.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO tổng quan hệ thống cho Admin Dashboard
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemOverviewDTO {
    
    // Tổng quan người dùng
    private Long totalUsers;
    private Long activeUsersToday;
    private Long activeUsersThisWeek;
    private Long activeUsersThisMonth;
    
    // Tổng quan hoạt động học tập
    private Long totalSessionsCompleted;
    private Long sessionsCompletedToday;
    private Long sessionsCompletedThisWeek;
    private Long sessionsCompletedThisMonth;
    
    // Tổng thời gian học (giây)
    private Long totalStudyTimeSeconds;
    private Long studyTimeToday;
    private Long studyTimeThisWeek;
    private Long studyTimeThisMonth;
    
    // Thống kê theo skill
    private SkillDistributionDTO skillDistribution;
    
    // Top performers
    private List<TopUserDTO> topUsersByStudyTime;
    private List<TopUserDTO> topUsersByAccuracy;
    private List<TopUserDTO> topUsersByStreak;
    
    // Xu hướng theo thời gian
    private List<DailyActivityDTO> dailyActivityTrend; // 30 ngày gần nhất
    
    // Timestamp
    private LocalDateTime generatedAt;
}
