package com.fit.coursemanagementservice.repository;

import com.fit.coursemanagementservice.entity.CourseFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseFeedbackRepository extends JpaRepository<CourseFeedback, Long> {
    List<CourseFeedback> findByCourseIdOrderByCreatedAtDesc(UUID courseId);
    List<CourseFeedback> findByUserIdOrderByCreatedAtDesc(UUID userId);

    // Các hàm lấy thống kê rating trung bình và tổng số lượng người đánh giá
    @Query("SELECT ROUND(AVG(f.rating), 1) FROM CourseFeedback f WHERE f.courseId = :courseId")
    Double getAverageRating(@Param("courseId") UUID courseId);
    @Query("SELECT COUNT(f.id) FROM CourseFeedback f WHERE f.courseId = :courseId")
    Long getTotalReviewers(@Param("courseId") UUID courseId);
}
