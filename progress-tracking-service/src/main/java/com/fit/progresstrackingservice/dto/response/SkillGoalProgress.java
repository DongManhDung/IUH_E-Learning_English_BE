package com.fit.progresstrackingservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillGoalProgress {
    private String skillName; // listening, speaking, writing, reading, practicing
    private Integer targetMinutes; // mục tiêu thời gian cho skill này
    private Integer completedMinutes; // thời gian đã học
    private Double completionRate; // % hoàn thành
    private Boolean isCompleted; // đã hoàn thành mục tiêu skill này?
}