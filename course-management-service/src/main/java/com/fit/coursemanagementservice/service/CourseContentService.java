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

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class CourseContentService {
    private final CourseRepository courseRepository;
    private final CourseContentRepository contentRepository;


    // Key: userId + courseId, Value: list of contentId đã trả
    private final Map<String, List<Long>> previewSessionMap = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Thêm CourseContent vào Course
    public CourseContent addCourseContent(UUID courseId, CourseContent content) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        content.setCourse(course);
        return contentRepository.save(content);
    }

    // Lấy danh sách Content
    public List<CourseContent> getAllContents(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        return contentRepository.findByCourseOrderByOrderIndexAsc(course);
    }

    // Lấy Content theo ID
    public CourseContent getContentById(Long contentId) {
        return contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("Content not found"));
    }

    // Cập nhật Content
    public CourseContent updateContent(Long contentId, CourseContentRequest request) throws JsonProcessingException {
        CourseContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("Content not found"));

        content.setContentType(request.getContentType());
        content.setContentDataJson(objectMapper.writeValueAsString(request.getContentDataJson()));
        content.setPreview(request.isPreview());
        content.setOrderIndex(request.getOrderIndex());

        return contentRepository.save(content);
    }

    // Xóa Content
    public void deleteContent(Long contentId) {
        CourseContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("Content not found"));
        contentRepository.delete(content);
    }

    // Lấy danh sách các preview content của một khóa học
    public List<CourseContent> getPreviewContents(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        return contentRepository.findByCourseAndIsPreviewTrueOrderByOrderIndexAsc(course);
    }

    // Dành cho học viên - Học viên lấy preview lesson tiếp theo theo index
    public CourseContent getNextPreviewContent(UUID userId, UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new IllegalStateException("Course is not published yet");
        }

        String key = userId.toString() + "_" + courseId.toString();
        List<Long> seen = previewSessionMap.getOrDefault(key, new ArrayList<>());

        List<CourseContent> remaining = contentRepository.findByCourseAndIsPreviewTrueOrderByOrderIndexAsc(course)
                .stream()
                .filter(c -> !seen.contains(c.getId()))
                .toList();

        if (remaining.isEmpty()) {
            previewSessionMap.remove(key); // reset session
            return null;
        }

        CourseContent nextContent = remaining.get(new Random().nextInt(remaining.size()));

        seen.add(nextContent.getId());
        previewSessionMap.put(key, seen);

        return nextContent;
    }
}
