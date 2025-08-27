package com.fit.praticingservice.entity;

import com.fit.praticingservice.constant.GrammarCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "grammars")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Grammar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "grammar_category")
    private GrammarCategory grammarCategory;

    @Column(name = "title_vietnamse", columnDefinition = "TEXT")
    private String titleVietnamse;

    @Column(name = "title_english", columnDefinition = "TEXT")
    private String titleEnglish;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "structure", columnDefinition = "TEXT")
    private String structure;

    @Column(name = "example", columnDefinition = "TEXT")
    private String example;

    @Column(name = "signal", columnDefinition = "TEXT")
    private String signal;

    @Column(name = "usage", columnDefinition = "TEXT")
    private String usage;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "common_mistake", columnDefinition = "TEXT")
    private String commonMistake;
}
