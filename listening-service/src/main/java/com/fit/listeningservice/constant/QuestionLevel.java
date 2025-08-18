package com.fit.listeningservice.constant;

public enum QuestionLevel {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    private final String level;

    QuestionLevel(String level) {
        this.level = level;
    }

    public String getLevel() {
        return level;
    }
}
