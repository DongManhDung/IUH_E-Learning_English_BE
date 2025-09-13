package com.fit.enrollmentservice.dto.request;

import lombok.*;

import java.util.UUID;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class EnrollRequest {
    private UUID userId;
    private UUID courseId;
}
