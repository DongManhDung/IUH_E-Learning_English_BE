package com.fit.readingservice.constant;

public enum SectionType {
    INCOMPLETE_SENTENCES("Incomplete Sentences"),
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
