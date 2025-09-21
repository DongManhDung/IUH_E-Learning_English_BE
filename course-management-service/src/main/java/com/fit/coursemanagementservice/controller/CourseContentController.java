package com.fit.coursemanagementservice.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.coursemanagementservice.constant.ContentType;
import com.fit.coursemanagementservice.dto.request.CourseContentRequest;
import com.fit.coursemanagementservice.entity.CourseContent;
import com.fit.coursemanagementservice.service.CourseContentService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/course-management-service/api/courses")
@RequiredArgsConstructor
public class CourseContentController {
    private final CourseContentService courseContentService;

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

        return courseContentService.addCourseContent(courseId, content);
    }

    // Lấy danh sách Content
    @GetMapping("/content/get-all-contents/{courseId}")
    public List<CourseContent> getAllContents(@PathVariable("courseId") UUID courseId) {
        return courseContentService.getAllContents(courseId);
    }

    // Lấy Content ID
    @GetMapping("/content/get-content-by-id/{contentId}")
    public CourseContent getContentById(@PathVariable("contentId") Long contentId) {
        return courseContentService.getContentById(contentId);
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
        return courseContentService.updateContent(contentId, request);
    }

    // Xóa Content
    @DeleteMapping("/content/delete-content/{contentId}")
    public void deleteContent(@PathVariable("contentId") Long contentId) {
        courseContentService.deleteContent(contentId);
    }

    // Lấy danh sách các preview content của một khóa học
    @GetMapping("/get-preview-contents/{courseId}")
    public List<CourseContent> previewCourse(@PathVariable("courseId") UUID courseId) {
        return courseContentService.getPreviewContents(courseId);
    }

    // Lấy tất cả ContentType enum
    @GetMapping("/content/get-all-content-types")
    public List<String> getAllContentTypes() {
        return Arrays.stream(ContentType.values())
                .map(Enum::name)
                .toList();
    }

    // Dành cho học viên - Học viên trải nghiệm nội dung học được publish
    @GetMapping("/course/get-preview-contents/{courseId}/next")
    public ResponseEntity<?> getNextPreviewContent(
            @PathVariable("courseId") UUID courseId,
            @RequestParam UUID userId
    ) {
        CourseContent content = courseContentService.getNextPreviewContent(userId, courseId);

        if (content == null) {
            return ResponseEntity.ok("Bạn đã học hết phần trải nghiệm. Vui lòng mua khóa học để tiếp tục.");
        }

        return ResponseEntity.ok(content);
    }

    // Tải excel mẫu
    @GetMapping("/content/download-excel-template/{courseId}")
    public void downloadTemplate(@PathVariable UUID courseId, HttpServletResponse response) throws IOException {
        courseContentService.generateTemplate(courseId, response);
    }

    // Nhập file excel
    @PostMapping("/content/upload-excel/{courseId}")
    public List<com.fit.coursemanagementservice.entity.CourseContent> importContents(
            @PathVariable UUID courseId,
            @RequestParam("file") MultipartFile file) throws IOException {
        return courseContentService.importContents(courseId, file);
    }
}
