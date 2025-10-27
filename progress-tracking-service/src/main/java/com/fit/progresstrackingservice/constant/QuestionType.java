package com.fit.progresstrackingservice.constant;

public enum QuestionType {
    READ_TEXT_ALOUD("Read Text Aloud"),
    DESCRIBE_PICTURE("Describe Picture"),
    RESPOND_TO_QUESTION("Respond To Question"),
    RESPOND_TO_QUESTION_WITH_INFO("Respond To Question With Info"),
    PROPOSE_SOLUTION("Propose Solution"),
    EXPRESS_OPINION("Express Opinion");;

    private final String content;

    QuestionType(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }


}
