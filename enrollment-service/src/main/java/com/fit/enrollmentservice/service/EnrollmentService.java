package com.fit.enrollmentservice.service;

import com.fit.enrollmentservice.constant.EnrollmentStatus;
import com.fit.enrollmentservice.constant.PaymentMethod;
import com.fit.enrollmentservice.dto.courseManagement.CourseContentDTO;
import com.fit.enrollmentservice.dto.courseManagement.CourseDTO;
import com.fit.enrollmentservice.dto.request.EnrollRequest;
import com.fit.enrollmentservice.dto.response.EnrollResponse;
import com.fit.enrollmentservice.dto.response.EnrollmentWithCourseResponse;
import com.fit.enrollmentservice.entity.Enrollment;
import com.fit.enrollmentservice.feign.CourseManagementClient;
import com.fit.enrollmentservice.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseManagementClient courseManagementClient;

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

    // Lấy nội dung của khóa học mà người dùng đã mua
    public List<EnrollmentWithCourseResponse> getMyCourses(UUID userId) {
        List<Enrollment> enrollments = enrollmentRepository.findByUserId(userId);

        return enrollments.stream().map(enrollment -> {
            CourseDTO course = courseManagementClient.getCourseById(enrollment.getCourseId());
            List<CourseContentDTO> contents = courseManagementClient.getAllContents(enrollment.getCourseId());

            return EnrollmentWithCourseResponse.builder()
                    .enrollmentId(enrollment.getId())
                    .courseId(course.getId())
                    .title(course.getTitle())
                    .description(course.getDescription())
                    .thumbnailUrl(course.getThumbnailUrl())
                    .duration(course.getDuration())
                    .level(course.getLevel().name())
                    .currency(course.getCurrency())
                    .enrolledAt(enrollment.getEnrolledAt())
                    .contents(contents)
                    .build();
        }).collect(Collectors.toList());
    }

}
