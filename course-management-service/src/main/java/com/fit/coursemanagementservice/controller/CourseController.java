package com.fit.coursemanagementservice.controller;

import com.fit.coursemanagementservice.entity.Course;
import com.fit.coursemanagementservice.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/course-management-service/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;

    // Tạo mới một khóa học
    @PostMapping("/create")
    public Course createCourse(@RequestBody Course course) {
        return courseService.createCourse(course);
    }

    // Lấy danh sách tất cả các khóa học
    @GetMapping("/all")
    public List<Course> getAllCourses() {
        return courseService.getAllCourses();
    }

    // Lấy chi tiết một khóa học theo ID
    @GetMapping("/{courseId}")
    public Course getCourseById(@PathVariable("courseId") UUID courseId) {
        return courseService.getCourseById(courseId);
    }

    // Cập nhật thông tin khóa học
    @PutMapping("/update/{courseId}")
    public Course updateCourse(@PathVariable("courseId") UUID courseId, @RequestBody Course updatedCourse) {
        return courseService.updateCourse(courseId, updatedCourse);
    }

    // Xóa một khóa học
    @DeleteMapping("/delete/{courseId}")
    public boolean deleteCourse(@PathVariable("courseId") UUID courseId) {
        return courseService.deleteCourse(courseId);
    }
}
