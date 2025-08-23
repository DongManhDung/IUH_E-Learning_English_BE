package com.fit.praticingservice.constant;

public enum Level {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    private final String level;


    Level(String level) {
        this.level = level;
    }

    public String getLevel() {
        return level;
    }
}
