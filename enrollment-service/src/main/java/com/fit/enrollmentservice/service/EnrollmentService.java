package com.fit.enrollmentservice.service;

import com.fit.enrollmentservice.constant.EnrollmentStatus;
import com.fit.enrollmentservice.constant.PaymentMethod;
import com.fit.enrollmentservice.dto.request.EnrollRequest;
import com.fit.enrollmentservice.dto.response.EnrollResponse;
import com.fit.enrollmentservice.entity.Enrollment;
import com.fit.enrollmentservice.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;

    // Tạo mới một enrollment cho user và course
    public Enrollment createEnrollment(UUID userId, UUID courseId, String courseName, String description, String courseThumbnail,
                                       BigDecimal coursePrice, UUID paymentId, BigDecimal amountPaid, String currency, PaymentMethod paymentMethod) {
        Enrollment enrollment = Enrollment.builder()
                .userId(userId)
                .courseId(courseId)
                .courseName(courseName)
                .description(description)
                .courseThumbnail(courseThumbnail)
                .coursePrice(coursePrice)
                .paymentId(paymentId)
                .amountPaid(amountPaid)
                .currency(currency)
                .paymentMethod(paymentMethod)
                .status(EnrollmentStatus.ACTIVE)
                .enrolledAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .progressPercentage(0)
                .build();

        return enrollmentRepository.save(enrollment);
    }

    // Lấy danh sách enrollment theo user
    public List<EnrollResponse> getEnrollmentsByUser(UUID userId) {
        List<Enrollment> enrollments = enrollmentRepository.findByUserId(userId);
        return enrollments.stream().map(e -> EnrollResponse.builder()
                .enrollmentId(e.getId())
                .userId(e.getUserId())
                .courseId(e.getCourseId())
                .courseName(e.getCourseName())
                .courseThumbnail(e.getCourseThumbnail())
                .coursePrice(e.getCoursePrice())
                .paymentId(e.getPaymentId())
                .amountPaid(e.getAmountPaid())
                .currency(e.getCurrency())
                .status(e.getStatus())
                .enrolledAt(e.getEnrolledAt())
                .updatedAt(e.getUpdatedAt())
                .completedAt(e.getCompletedAt())
                .cancelledAt(e.getCancelledAt())
                .progressPercentage(e.getProgressPercentage())
                .rating(e.getRating())
                .feedback(e.getFeedback())
                .build()
        ).toList();
    }

    // Lấy danh sách enrollment theo course
    public List<Enrollment> getEnrollmentsByCourse(UUID courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }

    // Hủy một enrollment
    public Enrollment cancelEnrollment(UUID enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        enrollment.setUpdatedAt(LocalDateTime.now());

        return enrollmentRepository.save(enrollment);
    }

    // Lấy tất cả enrollment
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }
}
