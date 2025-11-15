package com.fit.userservice.constant;

public enum UserLevel {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    UNDETERMINED("Undetermined");

    private final String levelName;

    UserLevel(String levelName) {
        this.levelName = levelName;
    }

    public String getLevelName() {
        return levelName;
    }
}
