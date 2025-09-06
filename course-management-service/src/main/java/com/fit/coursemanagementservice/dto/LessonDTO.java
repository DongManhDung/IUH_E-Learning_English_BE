package com.fit.coursemanagementservice.dto;

import com.fit.coursemanagementservice.constant.ServiceType;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LessonDTO {
    private String lessonId;
    private String title;
    private String content;
    private Integer orderIndex;
    private ServiceType serviceType;
}
