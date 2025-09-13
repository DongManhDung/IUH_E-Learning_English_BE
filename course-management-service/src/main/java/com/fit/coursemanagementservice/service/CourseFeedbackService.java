package com.fit.coursemanagementservice.service;

import com.fit.coursemanagementservice.dto.request.FeedbackRequest;
import com.fit.coursemanagementservice.entity.CourseFeedback;
import com.fit.coursemanagementservice.repository.CourseFeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseFeedbackService {
    private final CourseFeedbackRepository courseFeedbackRepository;

    // Dành cho học viên - chức năng gửi feedback sau khi trải nghiệm khóa học
    public CourseFeedback submitFeedback(UUID courseId, UUID userId, FeedbackRequest request) {
        if(request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        CourseFeedback feedback = CourseFeedback.builder()
                .courseId(courseId)
                .userId(userId)
                .feedbackText(request.getFeedbackText())
                .rating(request.getRating())
                .tags(request.getTags())
                .createdAt(LocalDateTime.now())
                .build();

        return courseFeedbackRepository.save(feedback);
    }

    // Lấy tất cả feedback của một khóa học
    public List<CourseFeedback> getFeedbacksByCourse(UUID courseId) {
        return courseFeedbackRepository.findByCourseIdOrderByCreatedAtDesc(courseId);
    }

    // Lấy tất cả feedback của một học viên
    public List<CourseFeedback> getFeedbacksByUser(UUID userId) {
        return courseFeedbackRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
