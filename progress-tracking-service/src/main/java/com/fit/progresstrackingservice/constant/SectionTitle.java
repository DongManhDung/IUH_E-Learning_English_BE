package com.fit.progresstrackingservice.constant;

public enum SectionTitle {
    INCOMPLETE_SENTENCES("Part 5: Incomplete Sentences"),
    TEXT_COMPLETION("Part 6: Text Completion"),
    READING_COMPREHENSION("Part 7: Reading Comprehension");

    private final String value;

    SectionTitle(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
