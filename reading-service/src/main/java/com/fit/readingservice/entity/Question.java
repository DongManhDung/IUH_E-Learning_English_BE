package com.fit.readingservice.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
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
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_number")
    private String questionNumber;

    @Column(name = "section_title")
    private String sectionTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private QuestionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "level")
    private QuestionLevel level;

    @Column(name = "question_text")
    private String questionText;

    @ElementCollection
    @Column(name = "options")
    private List<String> options;

    @Column(name = "correct_answer")
    private String correctAnswer;

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    @JsonBackReference
    private Item item;
}
