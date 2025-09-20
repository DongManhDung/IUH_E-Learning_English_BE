package com.fit.postservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;
import java.util.UUID;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class SectionDTO {
    private UUID sectionId;
    private int orderIndex;
    private int headingLevel;
    private String title;
    private String content;
    private List<String> exampleSentences;
    private String mediaUrl;
    private UUID postId;
}
