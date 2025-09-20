package com.fit.paymentservice.client;

import com.fit.paymentservice.constant.PaymentMethod;
import com.fit.paymentservice.dto.request.EnrollRequest;
import com.fit.paymentservice.dto.response.EnrollResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.UUID;

@FeignClient(name = "enrollment-service", url = "${payment-service.enrollment-service-url}")
public interface EnrollmentClient {
    @PostMapping("/enroll")
    void createEnrollment(@RequestParam UUID userId,
                          @RequestParam UUID courseId,
                          @RequestParam String courseName,
                          @RequestParam String description,
                          @RequestParam String courseThumbnail,
                          @RequestParam BigDecimal coursePrice,
                          @RequestParam UUID paymentId,
                          @RequestParam BigDecimal amountPaid,
                          @RequestParam String currency,
                          @RequestParam PaymentMethod paymentMethod
    );
}
