package com.fit.coursemanagementservice.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fit.coursemanagementservice.constant.ContentType;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CourseContentRequest {
    private ContentType contentType;
    private Object contentDataJson;
    @JsonProperty("isPreview")
    private boolean isPreview;
    private Integer orderIndex;
}
