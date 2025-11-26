package com.fit.praticingservice.constant;

public enum PartOfSpeech {
    NOUN("Noun", "Danh từ"),
    VERB("Verb", "Động từ"),
    ADJECTIVE("Adjective", "Tính từ"),
    ADVERB("Adverb", "Trạng từ"),
    PREPOSITION("Preposition", "Giới từ"),
    DETERMINER("Determiner", "Hạn định từ"),
    PRONOUN("Pronoun", "Đại từ"),
    CONJUNCTION("Conjunction", "Liên từ"),
    INTERJECTION("Interjection", "Thán từ");

    private final String displayName;
    private final String vietnameseTranslation;

    PartOfSpeech(String displayName, String vietnameseTranslation) {
        this.displayName = displayName;
        this.vietnameseTranslation = vietnameseTranslation;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getVietnameseTranslation() {
        return vietnameseTranslation;
    }
}
