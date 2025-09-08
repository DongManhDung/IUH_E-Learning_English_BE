package com.fit.coursemanagementservice.repository;

import com.fit.coursemanagementservice.constant.CourseStatus;
import com.fit.coursemanagementservice.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByStatus(CourseStatus status);

    // Tìm kiếm khóa học theo keyword (title hoặc description)
    @Query("SELECT c FROM Course c WHERE LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Course> searchAllCoursesByKeyword(@Param("keyword") String keyword);

    // Dành cho học viên - Tìm kiếm khóa học đã xuất bản theo keyword mô tả
    @Query("SELECT c FROM Course c WHERE c.status = :status AND " +
            "(LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Course> searchPublishedCoursesByKeyword(@Param("status") CourseStatus status,
                                        @Param("keyword") String keyword);

}
