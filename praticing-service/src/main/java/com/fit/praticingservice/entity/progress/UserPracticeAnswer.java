package com.fit.praticingservice.entity.progress;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_practice_answers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPracticeAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "activity_type", nullable = false)
    private String activityType; // "word", "grammar", "sentence", "video"
    
    @Column(name = "activity_id", nullable = false)
    private Long activityId;
    
    @Column(name = "exercise_type", nullable = false)
    private String exerciseType; // "multiple_choice", "scramble", "matching", etc.
    
    @Column(name = "question_number", nullable = false)
    private Integer questionNumber;
    
    @Column(name = "question_text", columnDefinition = "TEXT")
    private String questionText;
    
    @Column(name = "user_answer", columnDefinition = "TEXT")
    private String userAnswer;
    
    @Column(name = "correct_answer", columnDefinition = "TEXT")
    private String correctAnswer;
    
    @Column(name = "is_correct", nullable = false)
    private Boolean isCorrect;
    
    @Column(name = "question_type")
    private String questionType;
    
    @Column(name = "time_spent_seconds")
    private Double timeSpentSeconds;
    
    @Column(name = "answered_at")
    private LocalDateTime answeredAt;
    
    @PrePersist
    protected void onCreate() {
        answeredAt = LocalDateTime.now();
    }
}