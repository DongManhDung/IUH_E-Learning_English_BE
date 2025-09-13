package com.fit.coursemanagementservice.entity;

import com.fit.coursemanagementservice.constant.ContentType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "course_contents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseContent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_type")
    private ContentType contentType;

    @Column(columnDefinition = "TEXT", name = "content_data_json")
    private String contentDataJson; // dữ liệu JSON chuẩn entity của service học -> format sau này

    @Column(name = "is_preview")
    private boolean isPreview; // cho người dùng trải nghiệm trước

    @Column(name = "order_index")
    private Integer orderIndex;
}
