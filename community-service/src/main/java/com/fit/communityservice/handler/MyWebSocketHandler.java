package com.fit.communityservice.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fit.communityservice.entity.Message;
import com.fit.communityservice.service.MessageService;
import com.fit.communityservice.utils.IdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MyWebSocketHandler extends TextWebSocketHandler {
    // Lưu trữ tất cả kết nối WebSocket theo userId
    private final ConcurrentHashMap<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final MessageService messageService;
//    @Autowired
//    private GroupRepository groupRepository;
//    @Autowired
//    private UserRepository userRepository;

    public MyWebSocketHandler(MessageService messageService) {
        this.messageService = messageService;
        this.objectMapper.registerModule(new JavaTimeModule());

    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            sessions.put(String.valueOf(userId), session); // Convert Long to String
            System.out.println("User connected: " + userId);
        }
    }


    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        System.out.println("Received message: " + payload);
        try {
            Message chatMessage = objectMapper.readValue(payload, Message.class);

            Long receiverId = chatMessage.getReceiverID();


            WebSocketSession receiverSession = sessions.get(String.valueOf(receiverId));

            if (receiverSession != null && receiverSession.isOpen()) {
                receiverSession.sendMessage(new TextMessage(objectMapper.writeValueAsString(chatMessage)));
                System.out.println("Message delivered to user: " + receiverId);
            } else {
                System.out.println("Receiver " + receiverId + " is offline. Message stored in database.");
            }

            saveMessageToDatabase(chatMessage); // Lưu tin nhắn vào DynamoDB
        } catch (Exception e) {
            System.err.println("Error handling message: " + e.getMessage());
        }
    }


    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) throws Exception {
        Long userId = getUserIdFromSession(session);
        if (userId != null) {
            sessions.remove(String.valueOf(userId)); // Convert Long to String
            System.out.println("User disconnected: " + userId);
        }

    }

    private Long getUserIdFromSession(WebSocketSession session) {
        String query = session.getUri().getQuery();
        if (query != null && query.startsWith("userId=")) {
            try {
                return Long.parseLong(query.replace("userId=", ""));
            } catch (NumberFormatException e) {
                System.err.println("Invalid userId format: " + query);
            }
        }
        return null; // Trả về null nếu không có userId hoặc định dạng không hợp lệ
    }

    private void saveMessageToDatabase(Message message) {
        try {
            // Đảm bảo message có ID trước khi lưu
            if (message.getId() == null) {
                message.setId(IdGenerator.renderId()); // Sử dụng timestamp làm ID
            }
            messageService.sendMessage(message); // Sử dụng MessageService để lưu
            System.out.println("Message saved to database: " + message);
        } catch (Exception e) {
            System.err.println("Error saving message to database: " + e.getMessage());
        }
    }



    public void sendDeleteMessageNotification(Long receiverId, Long fromUserId) throws JsonProcessingException {

            // Nếu không phải nhóm (tin nhắn cá nhân), gửi thông báo đến receiverId
            WebSocketSession receiverSession = sessions.get(String.valueOf(receiverId));
            if (receiverSession != null && receiverSession.isOpen()) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "DELETE_MESSAGE");
                payload.put("from", fromUserId); // Người gửi lệnh xóa
                payload.put("to", receiverId);   // Người nhận thông báo
                String jsonPayload = objectMapper.writeValueAsString(payload);
                try {
                    receiverSession.sendMessage(new TextMessage(jsonPayload));
                    System.out.println("Sent DELETE_MESSAGE notification to user: " + receiverId);
                } catch (IOException e) {
                    System.err.println("Error sending DELETE_MESSAGE notification to user " + receiverId + ": " + e.getMessage());
                }
            } else {
                System.err.println("Receiver session is null or closed for user: " + receiverId);
            }

    }

    public void sendRecallMessageNotification(Long receiverId, Long senderId, Long messageId) throws JsonProcessingException {

            // Nếu không phải nhóm (tin nhắn cá nhân), gửi thông báo đến receiverId
            WebSocketSession session = sessions.get(String.valueOf(receiverId));
            if (session != null && session.isOpen()) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "RECALL_MESSAGE");
                payload.put("messageId", messageId);
                payload.put("senderId", senderId);
                String jsonPayload = objectMapper.writeValueAsString(payload);
                try {
                    session.sendMessage(new TextMessage(jsonPayload));
                    System.out.println("Sent RECALL_MESSAGE notification to user: " + receiverId);
                } catch (IOException e) {
                    System.err.println("Error sending RECALL_MESSAGE notification to user " + receiverId + ": " + e.getMessage());
                }
            } else {
                System.out.println("Không tìm thấy session WebSocket cho người dùng " + receiverId + " hoặc session đã đóng.");
            }

    }

    public void sendChatMessage(Message message) throws JsonProcessingException {
        Long receiverId = message.getReceiverID();

            // Nếu không phải nhóm (tin nhắn cá nhân), gửi tin nhắn đến receiverId
            WebSocketSession session = sessions.get(String.valueOf(receiverId));
            if (session != null && session.isOpen()) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "CHAT");
                payload.put("message", message); // Nguyên message
                String jsonPayload = objectMapper.writeValueAsString(payload);
                try {
                    session.sendMessage(new TextMessage(jsonPayload));
                    System.out.println("Sent CHAT message to user: " + receiverId);
                } catch (IOException e) {
                    System.err.println("Error sending CHAT message to user " + receiverId + ": " + e.getMessage());
                }
            } else {
                System.out.println("Không tìm thấy session WebSocket cho người dùng " + receiverId + " hoặc session đã đóng.");
            }

    }


    // Gửi thông báo khi người dùng gửi phản ứng (reaction) cho một tin nhắn
    public void sendReactNotification(Long userId, Long messageId, String reactionType) throws JsonProcessingException {

            // Nếu không phải nhóm (tin nhắn cá nhân), gửi thông báo đến userId
            WebSocketSession userSession = sessions.get(String.valueOf(userId));
            if (userSession != null && userSession.isOpen()) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "REACT");
                payload.put("messageId", messageId);
                payload.put("reactionType", reactionType);
                String jsonPayload = objectMapper.writeValueAsString(payload);
                try {
                    userSession.sendMessage(new TextMessage(jsonPayload));
                    System.out.println("Sent REACT notification to user: " + userId);
                } catch (IOException e) {
                    System.err.println("Error sending REACT notification: " + e.getMessage());
                }
            }

    }

    // Gửi thông báo khi người dùng xóa phản ứng (reaction) cho một tin nhắn
    public void sendRemoveReactNotification(Long userId, Long messageId) throws JsonProcessingException {
        // Kiểm tra xem userID có phải là groupId không
            // Nếu không phải nhóm (tin nhắn cá nhân), gửi thông báo đến userId
            WebSocketSession userSession = sessions.get(String.valueOf(userId));
            if (userSession != null && userSession.isOpen()) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "REMOVE_REACT");
                payload.put("messageId", messageId);
                String jsonPayload = objectMapper.writeValueAsString(payload);
                try {
                    userSession.sendMessage(new TextMessage(jsonPayload));
                    System.out.println("Sent REMOVE_REACT notification to user: " + userId);
                } catch (IOException e) {
                    System.err.println("Error sending REMOVE_REACT notification: " + e.getMessage());
                }
            }

    }

}
