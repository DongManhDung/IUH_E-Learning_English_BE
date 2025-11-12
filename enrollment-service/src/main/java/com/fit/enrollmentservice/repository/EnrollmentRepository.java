package com.fit.enrollmentservice.repository;

import com.fit.enrollmentservice.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
    List<Enrollment> findByUserId(UUID userId);
    List<Enrollment> findByCourseId(UUID courseId);
    boolean existsByUserIdAndCourseId(UUID userId, UUID courseId);
    @Query(value = "SELECT * FROM enrollments WHERE user_id = :userId AND course_id = :courseId LIMIT 1", nativeQuery = true)
    Optional<Enrollment> findByUserIdAndCourseId(UUID userId, UUID courseId);

    Optional<Enrollment> findByIdAndUserId(UUID enrollmentId, UUID userId);
}
