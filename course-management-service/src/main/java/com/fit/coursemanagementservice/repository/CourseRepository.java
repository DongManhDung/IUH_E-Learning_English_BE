package com.fit.coursemanagementservice.repository;

import com.fit.coursemanagementservice.constant.CourseStatus;
import com.fit.coursemanagementservice.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByStatus(CourseStatus status);

    // Tìm kiếm khóa học theo keyword (mô tả)
    List<Course> findByDescriptionContainingIgnoreCase(String keyword);

    // Dành cho học viên - Tìm kiếm khóa học đã xuất bản theo keyword mô tả
    List<Course> findByStatusAndDescriptionContainingIgnoreCase(
            CourseStatus status,
            String keyword
    );

}
