package com.fit.enrollmentservice.entity;

import com.fit.enrollmentservice.constant.EnrollmentStatus;
import com.fit.enrollmentservice.constant.PaymentMethod;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "enrollments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "course_id", nullable = false)
    private UUID courseId;

    @Column(name = "course_name")
    private String courseName;

    @Column(columnDefinition = "TEXT", name = "description", nullable = false)
    private String description;

    @Column(name = "course_thumbnail")
    private String courseThumbnail;

    @Column(name = "course_price")
    private BigDecimal coursePrice;

    @Column(name = "payment_id")
    private UUID paymentId;

    @Column(name = "amount_paid")
    private BigDecimal amountPaid;

    @Column(name = "currency")
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private EnrollmentStatus status; // ACTIVE, CANCELLED, COMPLETED

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;

    @Column(name = "enrolled_at")
    private LocalDateTime enrolledAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "progress_percentage")
    private Integer progressPercentage;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "feedback", length = 1000)
    private String feedback;

    @Column(columnDefinition = "TEXT")
    private String completedContentIdsJson;
}
