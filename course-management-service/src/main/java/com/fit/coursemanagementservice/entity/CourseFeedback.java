package com.fit.coursemanagementservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "course_feedbacks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id")
    private UUID courseId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(columnDefinition = "TEXT", name = "feedback_text")
    private String feedbackText;

    @Column(name = "rating")
    private Integer rating; // 1-5 sao

    @ElementCollection
    @CollectionTable(name = "course_feedback_tags", joinColumns = @JoinColumn(name = "feedback_id"))
    @Column(name = "tag")
    private List<String> tags; // ví dụ: "Nội dung tốt", "Đơn giản"

    // Tạo thêm tên ẩn danh từ userId, không lưu trong DB
    @Transient
    private String anonymousName;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
