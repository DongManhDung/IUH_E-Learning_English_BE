package com.fit.userservice.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "user_progress")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder @ToString
public class UserProgress {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    // last activity timestamp (UTC)
    @Column(name = "last_activity_ts", nullable = false)
    private Instant lastActivityTs;

    // last study date in user's local date (yyyy-MM-dd)
    @Column(name = "last_study_date")
    private LocalDate lastStudyDate;

    // cached streaks
    @Column(name = "current_streak")
    private Integer currentStreak;

    @Column(name = "longest_streak")
    private Integer longestStreak;

    @Column(name = "progress_percent")
    private Double progressPercent;

    @Column(name = "completed_exercises")
    private Long completedExercises;

    @Column(name = "total_exercises")
    private Double totalExercises;

    // Track an open session start time (null nếu không đang online)
    @Column(name = "current_session_start")
    private Instant currentSessionStart;

    // feedback, difficulty (fix type & semicolon)
    @Column(length = 4000)
    private String feedback;

    @Column(length = 100)
    private String difficulty;

    // OneToMany -> StudyDate (one UserProgress có nhiều StudyDate)
    @OneToMany(mappedBy = "userProgress",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    @Builder.Default
    @JsonManagedReference
    private Set<StudyDate> studyDates = new HashSet<>();

}