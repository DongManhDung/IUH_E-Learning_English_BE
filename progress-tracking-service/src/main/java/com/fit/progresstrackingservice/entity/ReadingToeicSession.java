package com.fit.progresstrackingservice.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fit.progresstrackingservice.constant.SectionTitle;
import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@DynamoDbBean
public class ReadingToeicSession {
    private Long Id;
    private String userId;
    private Long itemId;
    private Long sectionId;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private SectionTitle part;
    private Integer completionPercentage;
    private Long timeSpentSeconds;
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private List<IncorrectQuestion> incorrectQuestions = new ArrayList<>();
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime endTime;
    private Integer wrongCount = 0; // số câu sai

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }
}
