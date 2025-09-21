package com.fit.communityservice.entity;

import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;

@Data
@DynamoDbBean
public class Media {
    private Long mediaID;
    private Long messageID;
    private String mediaType;
    private String mediaURL;
    private String fileName;
    private Long fileSize;
    private String thumbnailURL;
    private Long uploaderId;
    private Long receiverId;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("mediaID")
    public Long getMediaID() {
        return mediaID;
    }

    public void setMediaID(Long mediaID) {
        this.mediaID = mediaID;
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("messageID")
    public Long getMessageID() {
        return messageID;
    }

    public void setMessageID(Long messageID) {
        this.messageID = messageID;
    }


}
