package com.fit.enrollmentservice.constant;

public enum ExerciseType {
    RECORD_AND_COMPARE,
    FILL_IN_BLANK_AUDIO,
    SHORT_ESSAY,
    READING_COMPREHENSION,
    QUIZ_MIXED;

    public static ExerciseType fromContentType(String contentType) {
        return switch (contentType) {
            case "SPEAKING" -> RECORD_AND_COMPARE;
            case "LISTENING" -> FILL_IN_BLANK_AUDIO;
            case "WRITING" -> SHORT_ESSAY;
            case "READING" -> READING_COMPREHENSION;
            case "PRATICING" -> QUIZ_MIXED;
            default -> throw new IllegalArgumentException("Unknown ContentType: " + contentType);
        };
    }
}
