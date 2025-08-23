package com.fit.praticingservice.entity;

import com.fit.praticingservice.constant.Level;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sentences")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Sentence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "english_sentence", columnDefinition = "TEXT")
    private String englishSentence;

    @Column(name = "vietnamese_translation", columnDefinition = "TEXT")
    private String vietnameseTranslation;

    @Column(name = "level")
    @Enumerated(EnumType.STRING)
    private Level level;
}
