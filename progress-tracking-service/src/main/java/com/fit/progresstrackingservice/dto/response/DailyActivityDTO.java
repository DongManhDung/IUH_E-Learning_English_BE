package com.fit.progresstrackingservice.dto.response;

import lombok.*;

import java.time.LocalDate;

/**
 * DTO hoạt động theo ngày
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyActivityDTO {
    
    private LocalDate date;
    private Long activeUsers;
    private Long sessionsCompleted;
    private Long studyTimeSeconds;
    private Double averageAccuracy;
}
