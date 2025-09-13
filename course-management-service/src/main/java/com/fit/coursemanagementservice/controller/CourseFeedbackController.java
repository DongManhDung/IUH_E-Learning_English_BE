package com.fit.coursemanagementservice.controller;

import com.fit.coursemanagementservice.dto.request.FeedbackRequest;
import com.fit.coursemanagementservice.entity.CourseFeedback;
import com.fit.coursemanagementservice.service.CourseFeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/course-management-service/api/courses")
@RequiredArgsConstructor
public class CourseFeedbackController {
    private final CourseFeedbackService courseFeedbackService;

    // Dành cho học viên - chức năng gửi feedback sau khi trải nghiệm khóa học
    @PostMapping("/feedbacks/{courseId}")
    public ResponseEntity<CourseFeedback> submitFeedback(
            @PathVariable("courseId") UUID courseId,
            @RequestParam("userId") UUID userId,
            @RequestBody FeedbackRequest request) {

        CourseFeedback feedback = courseFeedbackService.submitFeedback(courseId, userId, request);
        return ResponseEntity.ok(feedback);
    }

    // Lấy tất cả feedback của một khóa học
    @GetMapping("/feedbacks-by-course/{courseId}")
    public ResponseEntity<List<CourseFeedback>> getFeedbacksByCourse(@PathVariable("courseId") UUID courseId) {
        return ResponseEntity.ok(courseFeedbackService.getFeedbacksByCourse(courseId));
    }

    // Lấy tất cả feedback của một học viên
    @GetMapping("/feedbacks-by-user")
    public ResponseEntity<List<CourseFeedback>> getFeedbacksByUser(@RequestParam("userId") UUID userId) {
        return ResponseEntity.ok(courseFeedbackService.getFeedbacksByUser(userId));
    }

    // Lấy danh sách quick reaction tag gợi ý
    @GetMapping("/feedback-tags")
    public ResponseEntity<List<String>> getFeedbackTags() {
        List<String> tags = List.of("Nội dung tốt", "Dễ hiểu", "Thực hành nhiều", "Học nhanh", "Cần cải thiện");
        return ResponseEntity.ok(tags);
    }
}
