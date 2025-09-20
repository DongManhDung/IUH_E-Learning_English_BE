package com.fit.coursemanagementservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.coursemanagementservice.constant.CourseStatus;
import com.fit.coursemanagementservice.dto.request.CourseContentRequest;
import com.fit.coursemanagementservice.entity.Course;
import com.fit.coursemanagementservice.entity.CourseContent;
import com.fit.coursemanagementservice.repository.CourseContentRepository;
import com.fit.coursemanagementservice.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;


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
            course.setTitle(updatedCourse.getTitle());
            course.setDescription(updatedCourse.getDescription());
            course.setThumbnailUrl(updatedCourse.getThumbnailUrl());
            course.setPrice(updatedCourse.getPrice());
            course.setDiscountPrice(updatedCourse.getDiscountPrice());
            course.setCurrency(updatedCourse.getCurrency());
            course.setLevel(updatedCourse.getLevel());
            course.setDuration(updatedCourse.getDuration());

            if (updatedCourse.getStatus() != null) {
                // Nếu publish, set thêm publishedAt
                if (updatedCourse.getStatus() == CourseStatus.PUBLISHED && course.getPublishedAt() == null) {
                    course.setPublishedAt(LocalDateTime.now());
                }
                course.setStatus(updatedCourse.getStatus());
            }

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

    // Tìm kiếm khóa học theo keyword mô tả
    public List<Course> searchCourses(String keyword) {
        return courseRepository.searchAllCoursesByKeyword(keyword);
    }

    // Update status khóa học có kiểm tra trạng thái hợp lệ
    public Course updateCourseStatus(UUID courseId, CourseStatus newStatus) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        CourseStatus currentStatus = course.getStatus();

        // Validate transition
        if (!isValidTransition(currentStatus, newStatus)) {
            throw new IllegalStateException("Invalid status transition: " + currentStatus + " → " + newStatus);
        }

        course.setStatus(newStatus);
        return courseRepository.save(course);
    }
    private boolean isValidTransition(CourseStatus current, CourseStatus target) {
        return switch (current) {
            case DRAFT -> target == CourseStatus.PUBLISHED;
            case PUBLISHED -> target == CourseStatus.ARCHIVED;
            case ARCHIVED -> false;
        };
    }

    // Dành cho học viên - Lấy danh sách các khóa học đã xuất bản
    public List<Course> getPublishedCourses() {
        return courseRepository.findByStatus(CourseStatus.PUBLISHED);
    }

    // Dành cho học viên - Tìm kiếm khóa học đã xuất bản theo keyword mô tả
    public List<Course> searchPublishedCourses(String keyword) {
        return courseRepository.searchPublishedCoursesByKeyword(CourseStatus.PUBLISHED, keyword);
    }


}
