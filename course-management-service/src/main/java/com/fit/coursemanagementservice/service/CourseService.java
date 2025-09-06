package com.fit.coursemanagementservice.service;

import com.fit.coursemanagementservice.constant.CourseStatus;
import com.fit.coursemanagementservice.entity.Course;
import com.fit.coursemanagementservice.entity.CourseContent;
import com.fit.coursemanagementservice.repository.CourseContentRepository;
import com.fit.coursemanagementservice.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final CourseContentRepository contentRepository;

    // Tạo mới một khóa học
    public Course createCourse(Course course) {
        course.setStatus(CourseStatus.DRAFT);
        return courseRepository.save(course);
    }

    // Lấy danh sách tất cả các khóa học
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    // Lấy chi tiết một khóa học theo ID
    public Course getCourseById(UUID courseId) {
        return courseRepository.findById(courseId).orElse(null);
    }

    // Cập nhật thông tin khóa học
    public Course updateCourse(UUID courseId, Course updatedCourse) {
        return courseRepository.findById(courseId).map(course -> {
            course.setDescription(updatedCourse.getDescription());
            course.setPrice(updatedCourse.getPrice());
            course.setLevel(updatedCourse.getLevel());
            course.setDescription(updatedCourse.getDescription());
            course.setStatus(updatedCourse.getStatus());
            course.setCreatedAt(LocalDateTime.now());
            course.setUpdatedAt(LocalDateTime.now());
            return courseRepository.save(course);
        }).orElse(null);
    }

    // Xóa một khóa học
    public boolean deleteCourse(UUID courseId) {
        return courseRepository.findById(courseId).map(course -> {
            courseRepository.delete(course);
            return true;
        }).orElse(false);
    }

    // Thêm CourseContent vào Course
    public CourseContent addCourseContent(UUID courseId, CourseContent content) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        content.setCourse(course);
        return contentRepository.save(content);
    }
}
