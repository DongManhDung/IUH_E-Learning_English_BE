package com.fit.coursemanagementservice.entity;

import com.fit.coursemanagementservice.constant.ServiceType;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "course_lessons")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CourseLesson {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id")
    private UUID courseId;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_type")
    private ServiceType serviceType; // SPEAKING / LISTENING / ...

    @Column(name = "lesson_id")
    private String lessonId;

    @Column(name = "order_index")
    private Integer orderIndex;

    @Column(columnDefinition = "jsonb", name = "placeholder_payload")
    @Type(JsonBinaryType.class)
    private String placeholderPayload;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
