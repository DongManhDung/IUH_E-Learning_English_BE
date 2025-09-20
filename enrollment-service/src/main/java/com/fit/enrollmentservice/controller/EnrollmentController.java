package com.fit.enrollmentservice.controller;

import com.fit.enrollmentservice.constant.EnrollmentStatus;
import com.fit.enrollmentservice.constant.PaymentMethod;
import com.fit.enrollmentservice.dto.exercise.*;
import com.fit.enrollmentservice.dto.request.EnrollRequest;
import com.fit.enrollmentservice.dto.response.EnrollResponse;
import com.fit.enrollmentservice.dto.response.EnrollmentWithCourseResponse;
import com.fit.enrollmentservice.entity.Enrollment;
import com.fit.enrollmentservice.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    @GetMapping("/my-courses/{userId}/{courseId}")
    public EnrollmentWithCourseResponse getMyCourse(@PathVariable("userId") UUID userId, @PathVariable("courseId") UUID courseId) {
        return enrollmentService.getMyCourses(userId, courseId);
    }

    // Phần bài tập tương ứng
    // Bài tập Speaking nếu ExerciseType = RECORD_AND_COMPARE
    @PostMapping("check-speaking-exercise")
    public ResponseEntity<SpeakingExerciseResultDTO> checkSpeakingExercise(
            @RequestParam("userId") UUID userId,
            @RequestParam("enrollmentId") UUID enrollmentId,
            @RequestParam("contentId") Long contentId,
            @RequestParam("audioFile") MultipartFile audioFile
    ) {
        if (audioFile.isEmpty()) {
            throw new RuntimeException("File audio không được trống");
        }

        // Log để theo dõi loại file từ các thiết bị
        String contentType = audioFile.getContentType();
        String filename = audioFile.getOriginalFilename();
        System.out.println("Upload from client => contentType: " + contentType + ", filename: " + filename);

        // Chấp nhận audio/* hoặc video/* (webm, mp4)
        if (contentType != null && !(contentType.startsWith("audio/") || contentType.startsWith("video/"))) {
            throw new RuntimeException("Chỉ hỗ trợ file âm thanh/video có audio track");
        }

        // Validate extension fallback
        if (filename != null && !(filename.endsWith(".mp3") || filename.endsWith(".wav")
                || filename.endsWith(".m4a") || filename.endsWith(".aac")
                || filename.endsWith(".ogg") || filename.endsWith(".webm")
                || filename.endsWith(".mp4") || filename.endsWith(".3gp")
                || filename.endsWith(".caf"))) {
            throw new RuntimeException("Định dạng file không hợp lệ. Hỗ trợ: mp3, wav, m4a, aac, ogg, webm, mp4, 3gp, caf");
        }


        SpeakingExerciseResultDTO result = enrollmentService.checkSpeakingExercise(userId, enrollmentId, contentId, audioFile);
        return ResponseEntity.ok(result);
    }

    // Bài tập Listening nếu ExerciseType = FILL_IN_BLANK_AUDIO
    @PostMapping("check-listening-exercise")
    public ResponseEntity<ListeningExerciseResultDTO> checkSpeakingExercise(
            @RequestParam("userId") UUID userId,
            @RequestParam("enrollmentId") UUID enrollmentId,
            @RequestParam("contentId") Long contentId,
            @RequestParam("userAnswer") String userAnswer
    ){
        ListeningExerciseResultDTO result = enrollmentService.checkListeningExercise(userId, enrollmentId, contentId, userAnswer);
        return ResponseEntity.ok(result);
    }

    // Bài tập Reading nếu ExerciseType = READING_COMPREHENSION
    @PostMapping("check-reading-exercise")
    public ResponseEntity<ReadingExerciseResultDTO> checkReadingExercise(
            @RequestParam("userId") UUID userId,
            @RequestParam("enrollmentId") UUID enrollmentId,
            @RequestParam("contentId") Long contentId,
            @RequestParam("userAnswer") String userAnswer
    ){
        ReadingExerciseResultDTO result = enrollmentService.checkReadingExercise(userId, enrollmentId, contentId, userAnswer);
        return ResponseEntity.ok(result);
    }

    // Bài tập Writing nếu ExerciseType = SHORT_ESSAY
    @PostMapping("check-writing-exercise")
    public ResponseEntity<WritingExerciseResultDTO> checkWritingExercise(
            @RequestParam("userId") UUID userId,
            @RequestParam("enrollmentId") UUID enrollmentId,
            @RequestParam("contentId") Long contentId,
            @RequestBody String userEssay
    ){
        WritingExerciseResultDTO result = enrollmentService.checkWritingExercise(userId, enrollmentId, contentId, userEssay);
        return ResponseEntity.ok(result);
    }

    @PostMapping("check-praticing-exercise")
    public ResponseEntity<PracticingExerciseResultDTO> checkPraticingExercise(
            @RequestParam("userId") UUID userId,
            @RequestParam("enrollmentId") UUID enrollmentId,
            @RequestParam("contentId") Long contentId
    ){
        PracticingExerciseResultDTO result = enrollmentService.completePracticingExercise(userId, enrollmentId, contentId);
        return ResponseEntity.ok(result);
    }
}
