package com.fit.communityservice.entity;

import com.fit.communityservice.enums.ReactType;
import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@Data
@DynamoDbBean
public class Reaction {
    private Long id;
    private String userId;
    private ReactType reactionType;

    public Reaction() {
    }

    public Reaction( String userId,ReactType reactionType) {
        this.reactionType = reactionType;
        this.userId = userId;
    }

    @DynamoDbAttribute("id")
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}
