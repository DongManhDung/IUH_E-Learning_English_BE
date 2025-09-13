package com.fit.speakingservice.constant;

public enum Level {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    private final String levelName;

    Level(String levelName) {
        this.levelName = levelName;
    }

    public String getLevelName() {
        return levelName;
    }

    public static Level fromLevelName(String levelName) {
        for (Level l : Level.values()) {
            if (l.levelName.equalsIgnoreCase(levelName)) {
                return l;
            }
        }
        throw new IllegalArgumentException("Invalid level: " + levelName);
    }
}
