package com.fit.listeningservice.dto.quizDTO.request;

import lombok.*;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ConversationUpdateRequest {
    private String conversationName;
    private String audioUrl;
    private Long testId;
}
