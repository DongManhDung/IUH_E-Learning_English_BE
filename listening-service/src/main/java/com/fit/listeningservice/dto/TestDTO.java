package com.fit.listeningservice.dto;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TestDTO {
    private String testTitle;
    private String part;
    private List<ConversationDTO> conversations;
}
