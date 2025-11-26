package com.fit.progresstrackingservice.dto.response;

import lombok.*;

/**
 * DTO quick stats cho Admin Dashboard
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuickStatsDTO {
    
    // Overview
    private Long totalUsers;
    
    // Today stats
    private Long activeUsersToday;
    private Long totalSessionsToday;
    private Long totalStudyTimeToday;
    
    // This week stats
    private Long activeUsersThisWeek;
    private Long sessionsThisWeek;
    private Long studyTimeThisWeek;
    
    // This month stats
    private Long activeUsersThisMonth;
    private Long sessionsThisMonth;
    private Long studyTimeThisMonth;
}
