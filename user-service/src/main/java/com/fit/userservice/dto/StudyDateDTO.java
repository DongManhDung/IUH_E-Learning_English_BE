package com.fit.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyDateDTO {
    private Long id;
    private LocalDate StudyDate;
    private Instant firstLoginTs;
    private Instant lastLogoutTs;
    private Long totalStudySeconds;
    private Integer sessionCount;
}
