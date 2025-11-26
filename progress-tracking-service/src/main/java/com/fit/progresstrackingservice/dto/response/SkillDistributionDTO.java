package com.fit.progresstrackingservice.dto.response;

import lombok.*;

/**
 * DTO phân bố kỹ năng trong hệ thống
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillDistributionDTO {
    
    // Listening
    private Long listeningSessionsCount;
    private Long listeningTotalTimeSeconds;
    private Double listeningAverageAccuracy;
    
    // Speaking
    private Long speakingSessionsCount;
    private Long speakingTotalTimeSeconds;
    private Double speakingAverageAccuracy;
    
    // Writing
    private Long writingSessionsCount;
    private Long writingTotalTimeSeconds;
    private Double writingAverageScore;
    
    // Reading
    private Long readingSessionsCount;
    private Long readingTotalTimeSeconds;
    private Double readingAverageAccuracy;
    
    // Practicing
    private Long practicingSessionsCount;
    private Long practicingTotalTimeSeconds;
    private Double practicingAverageAccuracy;
}
