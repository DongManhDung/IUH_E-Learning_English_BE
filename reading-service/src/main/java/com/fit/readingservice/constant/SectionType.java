package com.fit.readingservice.constant;

public enum SectionType {
    ERROR_RECOGNITION("Error Recognition"),
    TEXT_COMPLETION("Text Completion"),
    READING_COMPREHENSION("Reading Comprehension");

    private final String displayName;

    SectionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

}
