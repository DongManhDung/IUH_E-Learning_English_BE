package com.fit.listeningservice.dto.quizDTO;

import com.fit.listeningservice.dto.TestDTO;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PartContainerDTO {
    // NestedDTO theo PartContainerDTO → Test → Conversation → Question
    private String part;
    private List<TestDTO> tests;
}
