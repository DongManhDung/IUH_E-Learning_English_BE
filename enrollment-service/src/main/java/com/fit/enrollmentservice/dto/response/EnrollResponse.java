package com.fit.enrollmentservice.dto.response;

import com.fit.enrollmentservice.constant.EnrollmentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EnrollResponse {
    private UUID enrollmentId;
    private UUID userId;
    private UUID courseId;
    private String courseName;
    private String courseThumbnail;
    private BigDecimal coursePrice;

    private UUID paymentId;
    private BigDecimal amountPaid;
    private String currency;

    private EnrollmentStatus status;
    private LocalDateTime enrolledAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;

    private Integer progressPercentage;
    private Integer rating;
    private String feedback;
}
