package com.fit.postservice.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fit.postservice.constant.PostCategory;
import com.fit.postservice.constant.PostLevel;
import com.fit.postservice.dto.SectionDTO;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PostDetailResponseDTO {
    private String title;
    private String slug;
    private String thumbnailUrl;
    private String metaDescription;
    private String excerpt;
    private String youtubeUrl;
    private PostCategory category;
    private PostLevel level;
    private String seoTitle;
    private List<String> keywords;
    private int readingTime;
    private int viewCount;
    private int likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SectionDTO> sections;
}
