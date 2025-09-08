package com.fit.paymentservice.dto.response;

import com.fit.paymentservice.constant.CourseStatus;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CourseInfoResponse {
    private UUID id;
    private String title;
    private CourseStatus status;
}
