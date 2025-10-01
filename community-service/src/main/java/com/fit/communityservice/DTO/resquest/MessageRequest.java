package com.fit.communityservice.DTO.resquest;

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
public class MessageRequest {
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

    // Thêm reactions vào MessageRequest
    private List<Reaction> reactions;
}
