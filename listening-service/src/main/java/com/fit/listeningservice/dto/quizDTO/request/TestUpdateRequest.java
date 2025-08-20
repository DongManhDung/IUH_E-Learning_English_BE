package com.fit.listeningservice.dto.quizDTO.request;

import lombok.*;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class TestUpdateRequest {
    private String testTitle;
    private Long partId;
}
