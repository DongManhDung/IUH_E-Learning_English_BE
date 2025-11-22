package com.fit.communityservice.DTO.resquest;

import com.fasterxml.jackson.annotation.JsonFormat;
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
    private Long id;
    private String content;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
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
