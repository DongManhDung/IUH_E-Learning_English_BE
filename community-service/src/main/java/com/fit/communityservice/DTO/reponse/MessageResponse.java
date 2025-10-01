package com.fit.communityservice.DTO.reponse;

import com.fit.communityservice.entity.Media;
import com.fit.communityservice.entity.Reaction;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class MessageResponse {
    private String id;
    private String content;
    private LocalDateTime sendDate;
    private String senderID;
    private String receiverID;
    private Boolean isRead;
    private Media media;
    private String status;
    private String type;
    private boolean deletedBySender = false;
    private boolean deletedByReceiver = false;
    private String typeWeb;

    // Thêm thông tin người gửi vào MessageResponse
    private String name;  // Tên người gửi
    private String avatar;  // Avatar người gửi

    //phần react tin nhắn
    private List<Reaction> reactions;
}
