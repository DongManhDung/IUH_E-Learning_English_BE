package com.fit.enrollmentservice.dto.courseManagement;

import com.fit.enrollmentservice.constant.ExerciseType;
import com.fit.enrollmentservice.constant.courseManagement.CourseContentType;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CourseContentDTO {
    private Long id;
    private CourseContentType contentType;
    private String contentDataJson;
    private boolean isPreview;
    private Integer orderIndex;
    private ExerciseType exerciseType;
}
