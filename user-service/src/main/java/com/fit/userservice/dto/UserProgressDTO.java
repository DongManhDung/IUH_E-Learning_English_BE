package com.fit.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProgressDTO {
    private String userId;
    private Instant lastActivityTs;
    private LocalDate lastStudyDate;
    private Integer currentStreak;
    private Integer longestStreak;
    private Double progressPercent;
    private Long completedExercises;
    private Double totalExercises;
    private Set<StudyDateDTO> studyDates;

}
