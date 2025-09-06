package com.fit.coursemanagementservice.controller;

import com.fit.coursemanagementservice.constant.CourseStatus;
import com.fit.coursemanagementservice.dto.AddLessonDTO;
import com.fit.coursemanagementservice.dto.CreateCourseDTO;
import com.fit.coursemanagementservice.entity.Course;
import com.fit.coursemanagementservice.entity.CourseLesson;
import com.fit.coursemanagementservice.repository.CourseLessonRepository;
import com.fit.coursemanagementservice.repository.CourseRepository;
import com.fit.coursemanagementservice.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/course-management-service/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;
    private final CourseRepository courseRepository;
    private final CourseLessonRepository courseLessonRepository;

    // Tạo mới 1 khóa học
    @PostMapping("/create-course")
    public Course createCourse(@RequestBody CreateCourseDTO createCourseDTO){
        Course course = new Course();
        course.setTitle(createCourseDTO.getTitle());
        course.setDescription(createCourseDTO.getDescription());
        course.setPrice(createCourseDTO.getPrice());
        course.setOwnerId(createCourseDTO.getOwnerId());
        course.setStatus(CourseStatus.DRAFT);
        course.setCreatedAt(LocalDateTime.now());
        course.setUpdatedAt(LocalDateTime.now());
        return courseRepository.save(course);
    }

    // Tạo lesson cho khóa học
    @PostMapping("/add-lesson/{courseId}")
    public CourseLesson addLesson(@PathVariable("courseId") UUID courseId,
                                  @RequestBody AddLessonDTO dto){
        CourseLesson lesson = new CourseLesson();
        lesson.setCourseId(courseId);
        lesson.setServiceType(dto.getServiceType());
        lesson.setOrderIndex(dto.getOrderIndex());
        lesson.setPlaceholderPayload(dto.getPlaceholderPayload());
        lesson.setCreatedAt(LocalDateTime.now());
        lesson.setUpdatedAt(LocalDateTime.now());
        return courseLessonRepository.save(lesson);
    }


}
