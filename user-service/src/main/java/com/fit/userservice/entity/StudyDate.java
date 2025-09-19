package com.fit.userservice.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "user_study_date")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder @ToString
public class StudyDate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Owner
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private UserProgress userProgress;

    // The date (yyyy-MM-dd) in user's local zone
    @Column(name = "study_date", nullable = false)
    private LocalDate studyDate;

    // earliest login timestamp on that date (UTC)
    @Column(name = "first_login_ts")
    private Instant firstLoginTs;

    // latest logout timestamp on that date (UTC)
    @Column(name = "last_logout_ts")
    private Instant lastLogoutTs;

    // accumulated seconds studied on that date (approx)
    @Column(name = "total_study_seconds")
    private Long totalStudySeconds;

    // optional: count of sessions in that date
    @Column(name = "session_count")
    private Integer sessionCount;
}
