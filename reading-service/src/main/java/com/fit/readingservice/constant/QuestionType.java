package com.fit.readingservice.constant;

public enum QuestionType {
    MULTIPLE_CHOICE("Multiple Choice");

    private final String type;

    QuestionType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

}
