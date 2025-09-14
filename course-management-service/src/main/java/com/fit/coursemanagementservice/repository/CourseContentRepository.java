package com.fit.coursemanagementservice.repository;

import com.fit.coursemanagementservice.entity.Course;
import com.fit.coursemanagementservice.entity.CourseContent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseContentRepository extends JpaRepository<CourseContent, Long> {
    List<CourseContent> findByCourseAndIsPreviewTrueOrderByOrderIndexAsc(Course course);
    List<CourseContent> findByCourseOrderByOrderIndexAsc(Course course);
}
