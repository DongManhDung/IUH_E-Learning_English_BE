package com.fit.paymentservice.service;

import com.fit.paymentservice.client.CourseClient;
import com.fit.paymentservice.constant.CourseStatus;
import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.dto.response.CourseInfoResponse;
import com.fit.paymentservice.dto.response.PaymentResponse;
import com.fit.paymentservice.entity.Payment;
import com.fit.paymentservice.repository.PaymentGateway;
import com.fit.paymentservice.repository.PaymentRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
//  private final RestTemplate restTemplate;
    private final CourseClient courseClient;
    private final PaymentGateway fakePaymentGateway;
    private final PaymentGateway vnPayGateway;

//    @Value("${payment-service.enrollment-service-url}")
//    private String enrollmentServiceUrl;

    public PaymentService(PaymentRepository paymentRepository,
                          CourseClient courseClient,
//                          RestTemplate restTemplate,
                          @Qualifier("fakePayment") PaymentGateway fakePaymentGateway,
                          @Qualifier("vnPay") PaymentGateway vnPayGateway) {
        this.paymentRepository = paymentRepository;
        this.courseClient = courseClient;
//        this.restTemplate = restTemplate;
        this.fakePaymentGateway = fakePaymentGateway;
        this.vnPayGateway = vnPayGateway;
    }

    // Tạo phương thức thanh toán
    public PaymentResponse makePayment(PaymentRequest request) {

        // Kiểm tra course tồn tại
        CourseInfoResponse course;
        try {
            course = courseClient.getCourseById(request.getCourseId());
        } catch (FeignException.NotFound e) {
            throw new RuntimeException("Course does not exist");
        }

        if (course == null) throw new RuntimeException("Course does not exist");

        // Kiểm tra course đã publish
        if (course.getStatus() != CourseStatus.PUBLISHED)
            throw new RuntimeException("Course is not published yet");

        // Chọn gateway
        PaymentGateway gateway;
        switch (request.getPaymentMethod()) {
            case FAKE_CREDIT_CARD, FAKE_MOMO, FAKE_BANK_TRANSFER:
                gateway = fakePaymentGateway;
                break;
            case FAKE_VN_PAY:
                gateway = vnPayGateway;
                break;
            default:
                throw new RuntimeException("Unsupported payment method");
        }


        // Thực hiện thanh toán
        PaymentStatus status = gateway.pay(request);

        Payment payment = Payment.builder()
                .userId(request.getUserId())
                .courseId(request.getCourseId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .paymentMethod(request.getPaymentMethod())
                .status(status)
                .redirectUrl(request.getRedirectUrl())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        paymentRepository.save(payment);

        // Nếu thanh toán SUCCESS → gọi enrollment-service
        if (status == PaymentStatus.SUCCESS) {
            // TODO: Gọi enrollment-service sau khi service này được triển khai
            /*
            Map<String, UUID> enrollRequest = Map.of(
                    "userId", request.getUserId(),
                    "courseId", request.getCourseId()
            );
            restTemplate.postForEntity(enrollmentServiceUrl, enrollRequest, Void.class);
            */
        }

        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .userId(payment.getUserId())
                .courseId(payment.getCourseId())
                .status(payment.getStatus())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .paymentMethod(payment.getPaymentMethod())
                .redirectUrl(payment.getRedirectUrl())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }

    // Thanh toán callback từ VNPay gateway
    public ResponseEntity<String> handleVNPayCallback(Map<String,String> params) {
        String orderId = params.get("vnp_TxnRef");
        String rspCode = params.get("vnp_ResponseCode");

        Payment payment = paymentRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if ("00".equals(rspCode)) {
            payment.setStatus(PaymentStatus.SUCCESS);
            // TODO: gọi enrollment-service
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }

        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
        return ResponseEntity.ok("OK");
    }

    // Lấy tất cả payment
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

}
