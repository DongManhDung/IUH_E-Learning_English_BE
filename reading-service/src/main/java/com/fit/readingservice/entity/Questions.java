package com.fit.readingservice.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fit.readingservice.constant.QuestionLevel;
import com.fit.readingservice.constant.QuestionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Questions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_number", nullable = false)
    private String questionNumber;

    @Column(name = "section_title", nullable = false)
    private String sectionTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private QuestionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "level", nullable = false)
    private QuestionLevel level;

    @Column(name = "question_text", nullable = false)
    private String questionText;

    @ElementCollection
    @Column(name = "options", nullable = false)
    private List<String> options;

    @Column(name = "correct_answer", nullable = false)
    private String correctAnswer;

    @Column(name = "explanation", nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @JsonManagedReference
    private Item item;
}
