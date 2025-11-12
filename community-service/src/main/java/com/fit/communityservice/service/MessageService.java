package com.fit.communityservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fit.communityservice.entity.Message;
import com.fit.communityservice.enums.ReactType;
import com.fit.communityservice.exception.GroupException;


import java.util.List;

public interface MessageService {
    void sendMessage(Message message) throws JsonProcessingException;

    List<Message> getMessagesBetweenUsers(String senderID, String receiverID);
    List<Message> findUnreadMessages(String receiverID, String senderID);

    Message getLatestMessageBetweenUsers(String senderID, String receiverID);
    void saveReadMess(List<Message> messages);

    void deleteMessagesBetweenUsers(String senderID, String receiverID);
    void recallMessage(Long messageId, String senderID, String receiverID);
    void forwardMessage(Long originalMessageId, String senderID, List<String> receiverIDs);
    void deleteMessageForUser(Long messageId, String userId);

    //hàm thêm react
    void addReactToMessage (Long messageId, String userId, ReactType reactType);
    void removeReactFromMessage (Long messageId, String userId);

}
