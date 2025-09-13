package com.fit.coursemanagementservice.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.coursemanagementservice.constant.ContentType;
import com.fit.coursemanagementservice.constant.CourseLevel;
import com.fit.coursemanagementservice.constant.CourseStatus;
import com.fit.coursemanagementservice.dto.request.CourseContentRequest;
import com.fit.coursemanagementservice.entity.Course;
import com.fit.coursemanagementservice.entity.CourseContent;
import com.fit.coursemanagementservice.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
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

    // Thêm CourseContent vào Course
    @PostMapping("/content/add-contents/{courseId}")
    public CourseContent addContent(
            @PathVariable("courseId") UUID courseId,
            @RequestBody CourseContentRequest request
    ) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        String jsonString = mapper.writeValueAsString(request.getContentDataJson());

        CourseContent content = CourseContent.builder()
                .contentType(request.getContentType())
                .contentDataJson(jsonString)
                .isPreview(request.isPreview())
                .orderIndex(request.getOrderIndex())
                .build();

        return courseService.addCourseContent(courseId, content);
    }

    // Lấy danh sách Content
    @GetMapping("/content/get-all-contents/{courseId}")
    public List<CourseContent> getAllContents(@PathVariable("courseId") UUID courseId) {
        return courseService.getAllContents(courseId);
    }

    // Lấy Content ID
    @GetMapping("/content/get-content-by-id/{contentId}")
    public CourseContent getContentById(@PathVariable("contentId") Long contentId) {
        return courseService.getContentById(contentId);
    }

    // Cập nhật Content
    @PutMapping("/content/update-content/{contentId}")
    public CourseContent updateContent(
            @PathVariable("contentId") Long contentId,
            @RequestBody CourseContentRequest request
    ) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        String jsonString = mapper.writeValueAsString(request.getContentDataJson());

        CourseContent content = CourseContent.builder()
                .contentType(request.getContentType())
                .contentDataJson(jsonString)
                .isPreview(request.isPreview())
                .orderIndex(request.getOrderIndex())
                .build();
        return courseService.updateContent(contentId, request);
    }

    // Xóa Content
    @DeleteMapping("/content/delete-content/{contentId}")
    public void deleteContent(@PathVariable("contentId") Long contentId) {
        courseService.deleteContent(contentId);
    }

    // Lấy danh sách các preview content của một khóa học
    @GetMapping("/get-preview-contents/{courseId}")
    public List<CourseContent> previewCourse(@PathVariable("courseId") UUID courseId) {
        return courseService.getPreviewContents(courseId);
    }

    // Lấy tất cả ContentType enum
    @GetMapping("/content/get-all-content-types")
    public List<String> getAllContentTypes() {
        return Arrays.stream(ContentType.values())
                .map(Enum::name)
                .toList();
    }

    // Lấy tất cả CourseStatus enum
    @GetMapping("/course/get-all-course-statuses")
    public List<String> getAllCourseStatuses() {
        return Arrays.stream(CourseStatus.values())
                .map(Enum::name)
                .toList();
    }

    // Lấy tất cả CourseLevel enum
    @GetMapping("/course/get-all-course-levels")
    public List<String> getAllCourseLevels() {
        return Arrays.stream(CourseLevel.values())
                .map(Enum::name)
                .toList();
    }

    // Tìm kiếm khóa học theo keyword mô tả
    @GetMapping("/course/search-courses")
    public List<Course> searchCourses(@RequestParam("keyword") String keyword) {
        return courseService.searchCourses(keyword);
    }

    // Chuyển đổi trạng thái khóa học
    /*
    Quy tắc:
       DRAFT → PUBLISHED (Được)
       PUBLISHED → ARCHIVED (Được)
       ARCHIVED → (Không thể đổi lại)
       Không cho phép DRAFT → ARCHIVED trực tiếp
       Không cho phép PUBLISHED → DRAFT
    */
    @PutMapping("/course/update-course-status/{courseId}")
    public ResponseEntity<?> updateCourseStatus(
            @PathVariable("courseId") UUID courseId,
            @RequestParam("status") CourseStatus status
    ) {
        try {
            Course updated = courseService.updateCourseStatus(courseId, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Dành cho học viên - Lấy danh sách các khóa học đã xuất bản
    @GetMapping("/course/for-students/get-all-published-courses")
    public List<Course> getPublishedCourses() {
        return courseService.getPublishedCourses();
    }

    // Dành cho học viên - Tìm kiếm khóa học đã xuất bản theo keyword mô tả
    @GetMapping("/course/for-students/search-published-courses")
    public List<Course> searchPublishedCourses(@RequestParam("keyword") String keyword) {
        return courseService.searchPublishedCourses(keyword);
    }

    // Dành cho học viên - Học viên trải nghiệm nội dung học được publish
    @GetMapping("/get-preview-contents/{courseId}/next")
    public ResponseEntity<?> getNextPreviewContent(
            @PathVariable("courseId") UUID courseId,
            @RequestParam UUID userId
    ) {
        CourseContent content = courseService.getNextPreviewContent(userId, courseId);

        if (content == null) {
            return ResponseEntity.ok("Bạn đã học hết phần trải nghiệm. Vui lòng mua khóa học để tiếp tục.");
        }

        return ResponseEntity.ok(content);
    }
}
