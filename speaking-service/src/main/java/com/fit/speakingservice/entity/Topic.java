package com.fit.speakingservice.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fit.speakingservice.constant.Level;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "topics")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Sau lấy tất cả các dữ liệu topic name làm chủ đề thay cho category
    @Column(name = "topic_name")
    private String topicName;

    @Column(name = "topic_url", columnDefinition = "TEXT")
    private String topicUrl;

    @Column(name = "video_title", columnDefinition = "TEXT")
    private String videoTitle;

    @Column(name = "video_url", columnDefinition = "TEXT")
    private String videoUrl;


    @Enumerated(EnumType.STRING)
    @Column(name = "level")
    private Level level;

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonManagedReference
    private List<Dialogue> dialogues;
}
