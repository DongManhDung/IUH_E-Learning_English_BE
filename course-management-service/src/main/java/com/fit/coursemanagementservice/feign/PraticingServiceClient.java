package com.fit.coursemanagementservice.feign;

import com.fit.coursemanagementservice.dto.LessonDTO;
import com.fit.coursemanagementservice.dto.request.LessonRequest;
import com.fit.coursemanagementservice.dto.response.LessonResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="praticing-service", url="${praticing-service.url}")
public interface PraticingServiceClient {
    @PostMapping("/api/lessons")
    LessonResponse createLesson(@RequestBody LessonRequest request);

    @GetMapping("/api/lessons/{lessonId}")
    LessonDTO getLesson(@PathVariable String lessonId);
}
