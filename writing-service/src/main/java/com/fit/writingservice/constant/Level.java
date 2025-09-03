package com.fit.writingservice.constant;

public enum Level {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    private final String displayName;

    Level(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    // Phương thức để lấy enum từ chuỗi
    public static Level fromDisplayName(String displayName) {
        for (Level level : Level.values()) {
            if (level.getDisplayName().equalsIgnoreCase(displayName)) {
                return level;
            }
        }
        return null;
    }
}
