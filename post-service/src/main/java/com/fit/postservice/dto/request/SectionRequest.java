package com.fit.postservice.dto.request;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SectionRequest {
    private UUID sectionId;
    private int orderIndex;
    private int headingLevel;
    private String title;
    private String content;
    private List<String> exampleSentences;
    private String mediaUrl;
    private UUID postId;
}
