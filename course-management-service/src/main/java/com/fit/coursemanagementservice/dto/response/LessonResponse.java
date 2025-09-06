package com.fit.coursemanagementservice.dto.response;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LessonResponse {
    private String lessonId;
    private String message;
}
