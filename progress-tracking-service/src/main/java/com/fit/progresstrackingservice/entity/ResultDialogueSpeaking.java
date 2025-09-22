package com.fit.progresstrackingservice.entity;

import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
@Data
@DynamoDbBean
public class ResultDialogueSpeaking {

    private Long dialogueId; // Biết user trả lời câu nào trong dialogue
    private String expectedAnswer;
    private String questionText;
    private String questionAudioUrl;
    private String userTranscript;
    private double accuracyPercent;
    private String feedback;

    public ResultDialogueSpeaking() {
    }


    @DynamoDbPartitionKey
    @DynamoDbAttribute("dialogueId")

    public Long getDialogueId() {
        return dialogueId;
    }

    public void setDialogueId(Long dialogueId) {
        this.dialogueId = dialogueId;
    }
}
