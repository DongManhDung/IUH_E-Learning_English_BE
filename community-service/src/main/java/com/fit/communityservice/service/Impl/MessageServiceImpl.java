package com.fit.communityservice.service.Impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fit.communityservice.entity.Message;
import com.fit.communityservice.entity.Reaction;
import com.fit.communityservice.enums.ReactType;
import com.fit.communityservice.exception.GroupException;
import com.fit.communityservice.handler.MyWebSocketHandler;
import com.fit.communityservice.repository.MessageRepository;
import com.fit.communityservice.service.MessageService;
import com.fit.communityservice.utils.IdGenerator;

import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MessageServiceImpl implements MessageService {
    private final MessageRepository repository;

    @Autowired
    private ObjectProvider<MyWebSocketHandler> myWebSocketHandlerProvider;

    @Autowired
    public MessageServiceImpl(MessageRepository repository) {
        this.repository = repository;
    }

    @Override
    public void sendMessage(Message message) throws JsonProcessingException {
        // Đảm bảo message có ID trước khi lưu
        if (message.getId() == null) {
            message.setId(IdGenerator.renderId());
        }
        repository.save(message);

            // Lấy MyWebSocketHandler một cách lazy khi cần dùng
            MyWebSocketHandler myWebSocketHandler = myWebSocketHandlerProvider.getIfAvailable();

    }

    @Override
    public List<Message> getMessagesBetweenUsers(String senderID, String receiverID) {
        return repository.findMessagesBetweenUsers(senderID, receiverID);
    }


    //xét trạng thái đọc tin nhắn
    @Override
    public List<Message> findUnreadMessages(String receiverID, String senderID) {
        return repository.findUnreadMessages(receiverID, senderID);
    }

    @Override
    public void saveReadMess(List<Message> messages) {
        repository.saveReadMess(messages);
    }
    @Override
    public Message getLatestMessageBetweenUsers(String senderID, String receiverID) {
        return repository.findLatestMessageBetweenUsers(senderID, receiverID);
    }



    @Override
    public void deleteMessagesBetweenUsers(String senderID, String receiverID) {
        repository.deleteMessagesBetweenUsers(senderID, receiverID);
        try {
            MyWebSocketHandler myWebSocketHandler = myWebSocketHandlerProvider.getIfAvailable();
            if (myWebSocketHandler != null) {
                myWebSocketHandler.sendDeleteMessageNotification(senderID, receiverID);
                myWebSocketHandler.sendDeleteMessageNotification(receiverID, senderID);
            } else {
                System.err.println("MyWebSocketHandler bean is not available.");
            }
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void recallMessage(Long messageId, String senderID, String receiverID) {
        // Xóa tin nhắn khỏi DynamoDB
        repository.recallMessage(messageId);

        // Gửi thông báo thu hồi tin nhắn qua WebSocket cho cả hai bên
        MyWebSocketHandler myWebSocketHandler = myWebSocketHandlerProvider.getIfAvailable();
        if (myWebSocketHandler != null) {
            try {
                // Gửi thông báo đến người nhận
                myWebSocketHandler.sendRecallMessageNotification(receiverID, senderID, messageId);
                // Gửi thông báo đến người gửi (để cập nhật UI nếu cần)
                myWebSocketHandler.sendRecallMessageNotification(senderID, senderID, messageId);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        } else {
            System.err.println("MyWebSocketHandler bean is not available.");
        }
    }

    @Override
    public void forwardMessage(Long originalMessageId, String senderID, List<String> receiverIDs) {
        Message original = repository.getMessageById(originalMessageId);
        if (original == null) {
            throw new RuntimeException("Không tìm thấy tin nhắn gốc");
        }

        for (String receiverId : receiverIDs) {
            Message newMsg = new Message();
            newMsg.setId(IdGenerator.renderId());
            newMsg.setSenderID(senderID);
            newMsg.setReceiverID(receiverId);
            newMsg.setContent(original.getContent());
            newMsg.setSendDate(LocalDateTime.now(ZoneOffset.UTC));
            newMsg.setIsRead(false);


            // Lưu tin nhắn vào cơ sở dữ liệu
            repository.save(newMsg);
            System.out.println("Saved forwarded message to " + receiverId + ", type: " + newMsg.getType());

            // Gửi tin nhắn qua WebSocket
            MyWebSocketHandler handler = myWebSocketHandlerProvider.getIfAvailable();
            if (handler != null) {
                try {
                    handler.sendChatMessage(newMsg); // Gửi cho người nhận (hoặc nhóm)
                } catch (Exception e) {
                    System.err.println("Error forwarding message to " + receiverId + ": " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.err.println("MyWebSocketHandler bean không khả dụng. Không thể gửi tin nhắn.");
            }
        }
    }

    @Override
    public void deleteMessageForUser(Long messageId, String userId) {
        repository.deleteMessageForUser(messageId, userId);
    }


    //thêm react vào tin nhắn
    @Override
    public void addReactToMessage(Long messageId, String userId, ReactType reactType) {
        // Tìm tin nhắn theo ID
        Message message = repository.getMessageById(messageId);
        if(message == null) {
            System.out.println("Message not found - trong hàm addReactToMessage ");
        }
        // Kiểm tra nếu reactions chưa được khởi tạo, tạo một mảng mới
        if (message.getReactions() == null) {
            message.setReactions(new Reaction());  // Khởi tạo mảng reactions nếu chưa có
        }

        // Tạo reaction mới với ID duy nhất
        Reaction newReaction = new Reaction(userId, reactType); // Tạo reaction mới
        message.setReactions(newReaction);
        // Lưu lại tin nhắn đã cập nhật reaction
        repository.save(message);  // Lưu tin nhắn với reactions mới

        // Gửi thông báo qua WebSocket cho người nhận
        MyWebSocketHandler myWebSocketHandler = myWebSocketHandlerProvider.getIfAvailable();
        if (myWebSocketHandler != null) {
            // Userid người cần thông báo
            if(userId.equals(message.getSenderID())) {
                userId = message.getReceiverID();
            } else {
                userId = message.getSenderID();
            }
            if(message.getType() != null && message.getType().equals("GROUP_CHAT")) {
                userId = message.getReceiverID();
            }   try {
                myWebSocketHandler.sendReactNotification(userId, messageId , String.valueOf(reactType));
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }

        } else {
            System.err.println("MyWebSocketHandler bean is not available.");
        }
    }

    @Override
    public void removeReactFromMessage(Long messageId, String userId) {
        // Tìm tin nhắn theo ID
        Message message = repository.getMessageById(messageId);
        if (message == null) {
            System.out.println("Message not found - trong hàm removeReactFromMessage ");
            return;
        }

        // Xóa reaction của người dùng khỏi tin nhắn
        if (message.getReactions() != null && message.getReactions().getUserId().equals(userId)) {
            message.setReactions(null); // Xóa reaction
        }

        // Lưu lại tin nhắn sau khi xóa reaction
        repository.save(message);

        // Gửi thông báo qua WebSocket cho người nhận
        MyWebSocketHandler myWebSocketHandler = myWebSocketHandlerProvider.getIfAvailable();
        if (myWebSocketHandler != null) {
            // Userid người cần thông báo
            if (userId.equals(message.getSenderID())) {
                userId = message.getReceiverID();
            } else {
                userId = message.getSenderID();
            }
            if (message.getType() != null && message.getType().equals("GROUP_CHAT")) {
                userId = message.getReceiverID();
            }


        } else {
            System.err.println("MyWebSocketHandler bean is not available.");
        }
    }



    @NotNull
    private Message getMessage(Long messageId, String userId, Message message) throws GroupException {
        MyWebSocketHandler myWebSocketHandler = myWebSocketHandlerProvider.getIfAvailable();
        if (myWebSocketHandler != null) {
            // Userid người cần thông báo
            if(userId.equals(message.getSenderID())) {
                userId = message.getReceiverID();
            } else {
                userId = message.getSenderID();
            }
            if(message.getType() != null ) {
                userId = message.getReceiverID();
            }
            try {
                myWebSocketHandler.sendRemoveReactNotification(userId, messageId);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }



        } else {
            throw new GroupException("MyWebSocketHandler bean is not available.");
        }
        return message;
    }
}

