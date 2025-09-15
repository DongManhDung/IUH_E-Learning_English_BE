package com.fit.enrollmentservice.controller;

import com.fit.enrollmentservice.constant.EnrollmentStatus;
import com.fit.enrollmentservice.constant.PaymentMethod;
import com.fit.enrollmentservice.dto.request.EnrollRequest;
import com.fit.enrollmentservice.dto.response.EnrollResponse;
import com.fit.enrollmentservice.dto.response.EnrollmentWithCourseResponse;
import com.fit.enrollmentservice.entity.Enrollment;
import com.fit.enrollmentservice.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/enrollment-service/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @PostMapping("/enroll")
    public ResponseEntity<EnrollResponse> createEnrollment(@RequestParam UUID userId,
                                                           @RequestParam UUID courseId,
                                                           @RequestParam String courseName,
                                                           @RequestParam String description,
                                                           @RequestParam String courseThumbnail,
                                                           @RequestParam BigDecimal coursePrice,
                                                           @RequestParam UUID paymentId,
                                                           @RequestParam BigDecimal amountPaid,
                                                           @RequestParam String currency,
                                                           @RequestParam PaymentMethod paymentMethod
                                                           ) {
        Enrollment enrollment = enrollmentService.createEnrollment(userId, courseId, courseName, description ,courseThumbnail,
                coursePrice, paymentId, amountPaid, currency, paymentMethod);

        EnrollResponse response = EnrollResponse.builder()
                .enrollmentId(enrollment.getId())
                .userId(enrollment.getUserId())
                .courseId(enrollment.getCourseId())
                .courseName(enrollment.getCourseName())
                .courseThumbnail(enrollment.getCourseThumbnail())
                .coursePrice(enrollment.getCoursePrice())
                .paymentId(enrollment.getPaymentId())
                .amountPaid(enrollment.getAmountPaid())
                .currency(enrollment.getCurrency())
                .status(enrollment.getStatus())
                .enrolledAt(enrollment.getEnrolledAt())
                .updatedAt(enrollment.getUpdatedAt())
                .progressPercentage(enrollment.getProgressPercentage())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<EnrollResponse>> getEnrollmentsByUser(@PathVariable("userId") UUID userId) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByUser(userId));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByCourse(@PathVariable("courseId") UUID courseId) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByCourse(courseId));
    }

    @PostMapping("/cancel/{enrollmentId}")
    public ResponseEntity<Enrollment> cancelEnrollment(@PathVariable("enrollmentId") UUID enrollmentId) {
        return ResponseEntity.ok(enrollmentService.cancelEnrollment(enrollmentId));
    }

    // Lấy tất cả enrollment
    @GetMapping("/all")
    public ResponseEntity<List<Enrollment>> getAllEnrollments() {
        return ResponseEntity.ok(enrollmentService.getAllEnrollments());
    }

    // Lấy nội dung của khóa học mà người dùng đã mua
    @GetMapping("/my-courses/{userId}")
    public List<EnrollmentWithCourseResponse> getMyCourses(@PathVariable("userId") UUID userId) {
        return enrollmentService.getMyCourses(userId);
    }
}
