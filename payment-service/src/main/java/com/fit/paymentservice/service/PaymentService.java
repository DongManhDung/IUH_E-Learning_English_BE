package com.fit.paymentservice.service;

import com.fit.paymentservice.client.CourseClient;
import com.fit.paymentservice.constant.CourseStatus;
import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.dto.response.CourseInfoResponse;
import com.fit.paymentservice.dto.response.PaymentResponse;
import com.fit.paymentservice.entity.Payment;
import com.fit.paymentservice.repository.PaymentRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
//    private final RestTemplate restTemplate;

    // Payment-service chỉ là lớp trung gian giữa 2 service kia
    // Dùng feign client để gọi sang course-service
    private final CourseClient courseClient;

//    @Value("${payment-service.enrollment-service-url}")
//    private String enrollmentServiceUrl;


    // Tạo phương thức thanh toán
    public PaymentResponse makePayment(PaymentRequest request) {
        // Kiểm tra khóa học tồn tại hay chưa
        CourseInfoResponse course;
        try {
            course = courseClient.getCourseById(request.getCourseId());
        } catch (FeignException.NotFound e) {
            throw new RuntimeException("Course does not exist");
        } catch (FeignException e) {
            throw new RuntimeException("Error calling Course-service");
        }

        // Kiểm tra khóa học đã có hay chưa
        if (course == null) {
            throw new RuntimeException("Course does not exist");
        }

        // Kiểm tra khóa học đã được xuất bản hay chưa
        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new RuntimeException("Course is not published yet");
        }

        // Tạo payment với trạng thái PENDING
        Payment payment = Payment.builder()
                .userId(request.getUserId())
                .courseId(request.getCourseId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        payment = paymentRepository.save(payment);

        // Xử lý thanh toán giả lập
        switch (request.getPaymentMethod()) {
            case FAKE_CREDIT_CARD -> payment.setStatus(PaymentStatus.SUCCESS);
            case FAKE_MOMO -> {
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                payment.setStatus(PaymentStatus.SUCCESS);
            }
            case FAKE_BANK_TRANSFER -> payment.setStatus(PaymentStatus.FAILED);
            default -> payment.setStatus(PaymentStatus.FAILED);
        }
        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        // Nếu thành công thì gọi enrollment-service
//        if (payment.getStatus() == PaymentStatus.SUCCESS) {
//            Map<String, UUID> enrollRequest = Map.of(
//                    "userId", request.getUserId(),
//                    "courseId", request.getCourseId()
//            );
//            restTemplate.postForEntity(enrollmentServiceUrl, enrollRequest, Void.class);
//        }

        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .userId(payment.getUserId())
                .courseId(payment.getCourseId())
                .status(payment.getStatus())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .paymentMethod(payment.getPaymentMethod())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
