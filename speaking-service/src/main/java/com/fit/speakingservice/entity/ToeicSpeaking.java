package com.fit.speakingservice.entity;

import com.fit.speakingservice.constant.Level;
import com.fit.speakingservice.constant.QuestionType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "toeic_speakings")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ToeicSpeaking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type")
    private QuestionType questionType;

    @Column(name = "question_content", columnDefinition = "TEXT")
    private String questionContent;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_level")
    private Level questionLevel;

    @Column(name = "response_time", columnDefinition = "TEXT")
    private String responseTime;

}
