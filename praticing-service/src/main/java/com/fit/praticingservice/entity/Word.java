package com.fit.praticingservice.entity;

import com.fit.praticingservice.constant.PartOfSpeech;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "words")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "part_of_speech")
    private PartOfSpeech partOfSpeech;

    @Column(name = "part_of_speech_vn_translation")
    private String partOfSpeechVnTranslation;

    @Column(name = "meaning")
    private String meaning;

    @Column(name = "example_eng", columnDefinition = "TEXT")
    private String exampleEng;

    @Column(name = "example_vn", columnDefinition = "TEXT")
    private String exampleVn;
}
