package com.fit.praticingservice.constant;

public enum GrammarCategory {
    STATEMENT("Loại câu"), TENSE("Thì");

    private final String displayName;

    GrammarCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
