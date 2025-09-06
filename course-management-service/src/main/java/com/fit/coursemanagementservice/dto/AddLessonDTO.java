package com.fit.coursemanagementservice.dto;

import com.fit.coursemanagementservice.constant.ServiceType;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AddLessonDTO {
    private ServiceType serviceType;
    private Integer orderIndex;
    private String placeholderPayload;
}
