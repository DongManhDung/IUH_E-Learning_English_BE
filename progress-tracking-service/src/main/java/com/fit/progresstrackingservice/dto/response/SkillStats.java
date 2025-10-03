package com.fit.progresstrackingservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillStats {
    private Long sessionsCompleted;
    private Long totalTimeSeconds;
    private Double averageScore;
    private Double highestScore;
    private Double improvementRate; // tỉ lệ cải thiện (%)
    private String strongestArea; // điểm mạnh nhất trong skill này
    private String weakestArea; // điểm yếu nhất cần cải thiện
}
