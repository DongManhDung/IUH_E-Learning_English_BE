package com.fit.enrollmentservice.dto.response;

import com.fit.enrollmentservice.dto.courseManagement.CourseContentDTO;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class EnrollmentWithCourseResponse {
    private UUID enrollmentId;
    private UUID courseId;
    private String title;
    private String description;
    private String thumbnailUrl;
    private int duration;
    private String level;
    private String currency;
    private LocalDateTime enrolledAt;
    private List<CourseContentDTO> contents;
}
