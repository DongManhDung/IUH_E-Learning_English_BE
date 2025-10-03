package com.fit.progresstrackingservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyProgress {
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private Integer studyTimeMinutes;
    private Integer sessionsCompleted;
    private Double averageAccuracy;

    // Breakdown theo skill
    private Integer listeningMinutes;
    private Integer speakingMinutes;
    private Integer writingMinutes;
    private Integer readingMinutes;
    private Integer practicingMinutes;

    // Goal completion status
    private Boolean dailyGoalAchieved;
}
