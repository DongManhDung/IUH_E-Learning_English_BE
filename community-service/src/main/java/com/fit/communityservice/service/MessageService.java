package com.fit.communityservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fit.communityservice.entity.Message;
import com.fit.communityservice.enums.ReactType;
import com.fit.communityservice.exception.GroupException;


import java.util.List;

public interface MessageService {
    void sendMessage(Message message) throws JsonProcessingException;

    List<Message> getMessagesBetweenUsers(Long senderID, Long receiverID);
    List<Message> findUnreadMessages(Long receiverID, Long senderID);

    Message getLatestMessageBetweenUsers(Long senderID, Long receiverID);
    void saveReadMess(List<Message> messages);

    void deleteMessagesBetweenUsers(Long senderID, Long receiverID);
    void recallMessage(Long messageId, Long senderID, Long receiverID);
    void forwardMessage(Long originalMessageId, Long senderID, List<Long> receiverIDs);
    void deleteMessageForUser(Long messageId, Long userId);

    //hàm thêm react
    void addReactToMessage (Long messageId, Long userId, ReactType reactType);
    void removeReactFromMessage (Long messageId, Long userId);

}
