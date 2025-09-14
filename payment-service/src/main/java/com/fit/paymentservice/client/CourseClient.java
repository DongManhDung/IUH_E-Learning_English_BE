package com.fit.paymentservice.client;

import com.fit.paymentservice.dto.response.CourseInfoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "course-service", url = "${payment-service.course-service-url}")
public interface CourseClient {
    @GetMapping("/{courseId}")
    CourseInfoResponse getCourseById(@PathVariable("courseId") UUID courseId);
}
