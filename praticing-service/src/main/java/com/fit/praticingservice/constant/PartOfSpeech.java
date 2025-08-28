package com.fit.praticingservice.constant;

public enum PartOfSpeech {
    NOUN("Noun"),
    VERB("Verb"),
    ADJECTIVE("Adjective"),
    ADVERB("Adverb"),
    PREPOSITION("Preposition"),
    DETERMINER("Determiner"),
    PRONOUN("Pronoun"),
    CONJUNCTION("Conjunction"),
    INTERJECTION("Interjection");

    private final String displayName;

     PartOfSpeech() {
        this.displayName = this.name().charAt(0) + this.name().substring(1).toLowerCase();
    }

    PartOfSpeech(String displayName) {
        this.displayName = displayName;
    }
}
