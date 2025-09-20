package com.fit.enrollmentservice.feign;

import com.fit.enrollmentservice.dto.courseManagement.CourseContentDTO;
import com.fit.enrollmentservice.dto.courseManagement.CourseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "course-management-service", url = "${enrollment-service.course-management-service-url}")
public interface CourseManagementClient {

    // Lấy tất cả nội dung của một khóa học theo ID khóa học
    @GetMapping("/content/get-all-contents/{courseId}")
    List<CourseContentDTO> getAllContents(@PathVariable("courseId") UUID courseId);

    @GetMapping("/{courseId}")
    CourseDTO getCourseById(@PathVariable("courseId") UUID courseId);
}
