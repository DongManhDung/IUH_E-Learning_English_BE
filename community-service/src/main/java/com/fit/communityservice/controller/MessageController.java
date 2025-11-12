package com.fit.communityservice.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fit.communityservice.DTO.resquest.ReactRequest;
import com.fit.communityservice.entity.Message;
import com.fit.communityservice.repository.MessageRepository;
import com.fit.communityservice.service.Impl.MessageServiceImpl;
import com.fit.communityservice.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/community-service/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService service;
    private final MessageServiceImpl messageServiceImpl;
    @Autowired
    private MessageRepository messageRepository;


    // lấy lịch sử tin nhắn giữa hai người.
    @GetMapping("/messages")
    public ResponseEntity<List<Message>> getMessages(
            @RequestParam String senderID,
            @RequestParam String receiverID) {
        List<Message> messages = service.getMessagesBetweenUsers(senderID, receiverID);
        return ResponseEntity.ok(messages);
    }

    //trạng thái đã xem / chưa xem message
    @GetMapping("/messages/unread/{receiverID}/{senderID}")
    public ResponseEntity<List<Message>> getUnreadMessages(@PathVariable String receiverID, @PathVariable String senderID) {
        List<Message> unreadMessages = service.findUnreadMessages(receiverID, senderID);
        return ResponseEntity.ok(unreadMessages);
    }
    // trạng thái đọc tin nhắn
    @PutMapping("/messages/read/{receiverID}/{senderID}")
    public ResponseEntity<?> markMessagesAsRead(@PathVariable String receiverID, @PathVariable String senderID) {
        List<Message> messages = service.getMessagesBetweenUsers(receiverID, senderID);

        for (Message message : messages) {
            if (!message.getIsRead()) {
                message.setIsRead(true); // Đánh dấu là đã đọc
            }
        }
        System.out.println("Marked messages as read: " + messages);
        service.saveReadMess(messages); // 🔹 Lưu trạng thái vào DB

        return ResponseEntity.ok("Messages marked as read");
    }
    // tin nhăn mới nhất
    @GetMapping("/latest-message")
    public ResponseEntity<Message> getLatestMessage(
            @RequestParam String senderID,
            @RequestParam String receiverID) {
        Message latestMessage = service.getLatestMessageBetweenUsers(senderID, receiverID);
        return latestMessage != null ? ResponseEntity.ok(latestMessage) : ResponseEntity.noContent().build();
    }



    // Xóa đoạn chat giữa hai người
    @DeleteMapping("/delete-chat/{senderID}/{receiverID}")
    public ResponseEntity<String> deleteChatBetweenUsers(
            @PathVariable String senderID,
            @PathVariable String receiverID) {
        if (senderID == null || receiverID == null ) {
            return ResponseEntity.badRequest().body("senderID và receiverID không được để trống.");
        }
        try {
            List<Message> messages = service.getMessagesBetweenUsers(senderID, receiverID);
            if (messages.isEmpty()) {
                return ResponseEntity.ok("Không có tin nhắn nào để xóa giữa " + senderID + " và " + receiverID + ".");
            }
            service.deleteMessagesBetweenUsers(senderID, receiverID);
            return ResponseEntity.ok("Đoạn chat đã được xóa thành công.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi khi xóa đoạn chat: " + e.getMessage());
        }
    }

    // Thu hồi tin nhắn
    @DeleteMapping("/recall/{messageId}/{senderID}/{receiverID}")
    public ResponseEntity<String> recallMessage(@PathVariable Long messageId,
                                                @PathVariable String senderID,
                                                @PathVariable String receiverID) {
        try {
            service.recallMessage(messageId, senderID, receiverID);
            return ResponseEntity.ok("Tin nhắn được thu hồi thành công.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi thu hồi tin nhắn: " + e.getMessage());
        }
    }




    // Thêm react vào tin nhắn
    @PostMapping("/{messageId}/react")
    public ResponseEntity<Message> addReact(@PathVariable Long messageId, @RequestBody ReactRequest reactRequest) {
        try {
            // Gọi service để thêm react vào tin nhắn
            service.addReactToMessage(messageId, reactRequest.getUserId(), reactRequest.getReactType());

            // Lấy lại tin nhắn đã cập nhật từ repository
            Message updatedMessage = messageRepository.getMessageById(messageId);

            // Trả về tin nhắn đã cập nhật
            return ResponseEntity.ok(updatedMessage);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }


    @DeleteMapping("/{messageId}/react/{userId}")
    public ResponseEntity<Message> removeReact(@PathVariable Long messageId, @PathVariable String userId) {
        try {
            // Gọi service để xóa reaction của người dùng
            messageServiceImpl.removeReactFromMessage(messageId, userId);
            // Lấy lại tin nhắn đã cập nhật từ repository
            Message updatedMessage = messageRepository.getMessageById(messageId);

            // Trả về tin nhắn đã cập nhật
            return ResponseEntity.ok(updatedMessage);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }


}
