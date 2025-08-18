package com.fit.listeningservice.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ConversationDTO {
    private String conversationName;
    private String audioUrl;
    private List<QuestionDTO> questions;
}
