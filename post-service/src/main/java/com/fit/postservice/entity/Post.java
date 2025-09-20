package com.fit.postservice.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fit.postservice.constant.PostCategory;
import com.fit.postservice.constant.PostLevel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "posts")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Post {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "slug")
    private String slug;

    @Column(columnDefinition = "TEXT", name = "thumbnail_url")
    private String thumbnailUrl;

    @Column(name = "meta_description", nullable = false)
    private String metaDescription; // Giới thiệu sơ lược

    @Column(name = "excerpt", columnDefinition = "TEXT")
    private String excerpt; // Nội dung tóm tắt

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @Column(name = "youtube_url", columnDefinition = "TEXT")
    private String youtubeUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private PostCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "level")
    private PostLevel level;

    @Column(name = "create_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "update_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "view_count")
    private int viewCount;

    @Column(name = "like_count")
    private int likeCount;

    @Column(name = "seo_title")
    private String seoTitle;

    @ElementCollection
    @CollectionTable(name = "post_keywords", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "keywords")
    private List<String> keywords;

    @Column(name = "reading_time")
    private int readingTime; // Thời gian đọc ước tính (tính bằng phút)


    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Section> sections;
}
