package com.fit.progresstrackingservice.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * DTO thống kê hoạt động chi tiết theo khoảng thời gian
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityStatsDTO {
    
    private LocalDate startDate;
    private LocalDate endDate;
    
    // Tổng quan
    private Long totalUsers;
    private Long totalSessions;
    private Long totalStudyTimeSeconds;
    private Double averageAccuracy;
    
    // Phân bố theo skill (key: skill name, value: session count)
    private Map<String, Long> sessionsBySkill;
    private Map<String, Long> studyTimeBySkill;
    
    // Phân bố theo level
    private Map<String, Long> sessionsByLevel;
    
    // Growth metrics
    private Double userGrowthRate; // % tăng trưởng user
    private Double activityGrowthRate; // % tăng trưởng hoạt động
}
