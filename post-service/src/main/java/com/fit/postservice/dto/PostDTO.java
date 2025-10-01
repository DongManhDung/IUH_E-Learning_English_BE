package com.fit.postservice.dto;

import com.fit.postservice.constant.PostCategory;
import com.fit.postservice.constant.PostLevel;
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
public class PostDTO {
    private UUID id;
    private String title;
    private String slug;
    private String thumbnailUrl;
    private String metaDescription;
    private String excerpt;
    private UUID authorId;
    private String youtubeUrl;
    private PostCategory category;
    private PostLevel level;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int viewCount;
    private int likeCount;
    private String seoTitle;
    private List<String> keywords;
    private int readingTime;
}
