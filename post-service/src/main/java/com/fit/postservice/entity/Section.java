package com.fit.postservice.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "sections")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Section {
    @Id
    @GeneratedValue
    private UUID sectionId;

    @Column(name = "order_index")
    private int orderIndex;

    @Column(name = "heading_level")
    private int headingLevel; // 1 ~ 6 (H1 → H6)

    @Column(name = "title", nullable = false)
    private String title; // Tiêu đề con trong bài viết

    @Column(columnDefinition = "TEXT")
    private String content; // Nội dung trong tiêu đề

    @ElementCollection
    @Column(name = "example_sentences")
    @CollectionTable(name = "section_example_sentences", joinColumns = @JoinColumn(name = "section_id"))
    private List<String> exampleSentences; // Các câu ví dụ minh họa

    @Column(name = "media_url", columnDefinition = "TEXT")
    private String mediaUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    @JoinColumn(name = "post_id")
    private Post post;
}
