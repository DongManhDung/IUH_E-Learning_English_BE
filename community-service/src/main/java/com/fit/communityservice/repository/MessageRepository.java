package com.fit.communityservice.repository;


import com.fit.communityservice.entity.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;


import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class MessageRepository {

    private final DynamoDbTable<Message> table;

    @Autowired
    public MessageRepository(DynamoDbEnhancedClient enhancedClient) {
        this.table = enhancedClient.table("Message", TableSchema.fromBean(Message.class));
//        this.userTable = enhancedClient.table("User", TableSchema.fromBean(User.class));
    }

    public void save(Message message) {
        System.out.println("Saving message to DynamoDB: " + message);
        table.putItem(message);
    }



    public List<Message> findMessagesBetweenUsers(String currentUserId, String otherUserId) {
        return table.scan().items().stream()
                .filter(message ->
                        message.getSenderID() != null &&
                                message.getReceiverID() != null &&
                                (
                                        (message.getSenderID().equals(currentUserId) && message.getReceiverID().equals(otherUserId) && !message.isDeletedBySender())
                                                ||
                                                (message.getSenderID().equals(otherUserId) && message.getReceiverID().equals(currentUserId) && !message.isDeletedByReceiver())
                                )
                )
                .collect(Collectors.toList());
    }

    //hàm tăng tốc độ lấy tin nhắn
    public List<Message> findUnreadMessages(String receiverID, String senderID) {
        if (receiverID == null || senderID == null) {
            return Collections.emptyList();
        }

        return table.scan() // quét toàn bộ bảng
                .items()
                .stream()
                .filter(message -> {
                    boolean receiverMatch = receiverID.equals(message.getReceiverID());
                    boolean senderMatch = senderID.equals(message.getSenderID());
                    boolean unread = message.getIsRead() == null || !message.getIsRead();
                    return receiverMatch && senderMatch && unread;
                })
                .sorted(Comparator.comparing(Message::getSendDate, Comparator.nullsLast(Comparator.naturalOrder()))) // sắp xếp theo thời gian
                .collect(Collectors.toList());
    }

    // 🔹 Thêm phương thức lưu tất cả tin nhắn đã đọc
    public void saveReadMess(List<Message> messages) {
        for (Message message : messages) {
            table.putItem(message);
        }
    }
    public Message findLatestMessageBetweenUsers(String senderID, String receiverID) {
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh"); // Chuyển đổi về múi giờ Việt Nam

        return table.scan().items().stream()
                .filter(message ->
                        (message.getReceiverID() != null && message.getSenderID() != null) &&
                                ((message.getSenderID().equals(senderID) && message.getReceiverID().equals(receiverID)) ||
                                (message.getSenderID().equals(receiverID) && message.getReceiverID().equals(senderID))))
                .max(Comparator.comparing(m -> m.getSendDate().atZone(zoneId).toInstant())) // So sánh theo múi giờ Việt Nam
                .orElse(null);
    }

    public int getUnreadMessagesCount(String receiverID, String senderID) {
        List<Message> unreadMessages = table.scan().items().stream()
                .filter(message ->
                        message.getReceiverID() != null &&
                                message.getSenderID() != null &&
                                message.getReceiverID().equals(receiverID) &&
                                message.getSenderID().equals(senderID) &&
                                !message.getIsRead()
                )
                .collect(Collectors.toList());
        return unreadMessages.size();
    }


    public void deleteMessagesBetweenUsers(String senderID, String receiverID) {
        // Tìm tất cả tin nhắn giữa senderID và receiverID
        List<Message> messagesToDelete = findMessagesBetweenUsers(senderID, receiverID);

        if (messagesToDelete.isEmpty()) {
            System.out.println("No messages to delete between " + senderID + " and " + receiverID);
            return;
        }

        // Xóa từng tin nhắn
        for (Message message : messagesToDelete) {
            try {

                if(message.getSenderID().equals(senderID)) {
                    message.setDeletedBySender(true);
                } else if (message.getSenderID().equals(receiverID)) {
                    message.setDeletedByReceiver(true);
                }
                table.putItem(message);
            } catch (Exception e) {
                System.err.println("Error deleting message: " + e.getMessage());
                throw new RuntimeException("Lỗi khi xóa tin nhắn: " + e.getMessage());
            }
        }
    }

    public void recallMessage(Long messageId) {
        try {
            Key key = Key.builder().partitionValue(messageId).build();

            Message oldMessage = table.getItem(r -> r.key(key));
            if (oldMessage != null) {
                oldMessage.setContent("Tin nhắn đã được thu hồi");
                oldMessage.setType("RECALL_MESSAGE");
                table.updateItem(oldMessage);
                System.out.println("Recalled message (content updated): " + oldMessage);
            } else {
                System.err.println("Không tìm thấy tin nhắn để thu hồi");
            }
        } catch (Exception e) {
            System.err.println("Error recalling message: " + e.getMessage());
            throw new RuntimeException("Error recalling message: " + e.getMessage());
        }
    }

    public Message getMessageById(Long messageId) {
        try {
            Key key = Key.builder().partitionValue(messageId).build();
            return table.getItem(key);
        } catch (Exception e) {
            System.err.println("Error retrieving message by ID: " + e.getMessage());
            return null;
        }
    }

    public void deleteMessageForUser(Long messageId, String userId) {
        Message message = getMessageById(messageId);
        if (message == null) {
            System.out.println("Message not found");
            return;
        }

        if (userId.equals(message.getSenderID())) {
            message.setDeletedBySender(true);
        } else if (userId.equals(message.getReceiverID())) {
            message.setDeletedByReceiver(true);
        } else {
            System.out.println("User is neither sender nor receiver");
            return;
        }
        table.putItem(message);
    }

}
