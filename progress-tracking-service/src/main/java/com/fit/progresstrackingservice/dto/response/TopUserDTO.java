package com.fit.progresstrackingservice.dto.response;

import lombok.*;

/**
 * DTO cho top user trong hệ thống
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopUserDTO {
    
    private String userId;
    private String username;
    private String email;
    
    // Metric value
    private Long studyTimeSeconds;
    private Double accuracy;
    private Integer streak;
    private Long sessionsCompleted;
    
    // Rank
    private Integer rank;
}
