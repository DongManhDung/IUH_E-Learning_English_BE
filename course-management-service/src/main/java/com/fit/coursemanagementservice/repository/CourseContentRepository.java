package com.fit.coursemanagementservice.repository;

import com.fit.coursemanagementservice.entity.Course;
import com.fit.coursemanagementservice.entity.CourseContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseContentRepository extends JpaRepository<CourseContent, Long> {
    List<CourseContent> findByCourseAndIsPreviewTrueOrderByOrderIndexAsc(Course course);
    List<CourseContent> findByCourseOrderByOrderIndexAsc(Course course);

    // Lấy 1 preview cho học viên học từng bước
    Optional<CourseContent> findFirstByCourseAndIsPreviewTrueAndOrderIndexGreaterThanEqualOrderByOrderIndexAsc(
            Course course, int orderIndex);
}
