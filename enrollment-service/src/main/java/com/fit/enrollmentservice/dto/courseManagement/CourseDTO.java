package com.fit.enrollmentservice.dto.courseManagement;

import com.fit.enrollmentservice.constant.courseManagement.CourseLevel;
import com.fit.enrollmentservice.constant.courseManagement.CourseStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CourseDTO {
    private UUID id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private UUID instructorId;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private String currency;
    private CourseLevel level;
    private int duration;
    private CourseStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
    private int totalEnrollments;
}
