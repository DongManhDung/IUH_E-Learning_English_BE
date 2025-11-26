package com.fit.progresstrackingservice.dto.response;

import lombok.*;

import java.util.List;

/**
 * DTO thống kê engagement của người dùng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEngagementDTO {
    
    // Tỷ lệ người dùng hoạt động
    private Double dailyActiveUsersRate;
    private Double weeklyActiveUsersRate;
    private Double monthlyActiveUsersRate;
    
    // Retention metrics
    private Double day1RetentionRate;
    private Double day7RetentionRate;
    private Double day30RetentionRate;
    
    // Engagement levels
    private Long highlyEngagedUsers; // >30 phút/ngày
    private Long moderatelyEngagedUsers; // 10-30 phút/ngày
    private Long lowEngagedUsers; // <10 phút/ngày
    private Long inactiveUsers; // không hoạt động 7 ngày
    
    // Average metrics
    private Double averageSessionsPerUser;
    private Double averageStudyTimePerUser;
    private Double averageStreakPerUser;
}
