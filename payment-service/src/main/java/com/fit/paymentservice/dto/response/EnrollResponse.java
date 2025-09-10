package com.fit.paymentservice.dto.response;

import com.fit.paymentservice.constant.EnrollmentStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class EnrollResponse {
    private UUID id;
    private UUID userId;
    private UUID courseId;
    private EnrollmentStatus status;
    private LocalDateTime enrolledAt;
    private LocalDateTime updatedAt;
}
