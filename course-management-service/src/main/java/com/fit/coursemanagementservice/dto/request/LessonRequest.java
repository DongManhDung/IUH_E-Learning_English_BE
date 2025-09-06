package com.fit.coursemanagementservice.dto.request;

import lombok.*;

import java.util.UUID;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LessonRequest {
    private UUID originCourseId;
    private String payload;
}
