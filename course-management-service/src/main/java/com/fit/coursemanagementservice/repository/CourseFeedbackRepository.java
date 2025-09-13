package com.fit.coursemanagementservice.repository;

import com.fit.coursemanagementservice.entity.CourseFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseFeedbackRepository extends JpaRepository<CourseFeedback, Long> {
    List<CourseFeedback> findByCourseIdOrderByCreatedAtDesc(UUID courseId);
    List<CourseFeedback> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
