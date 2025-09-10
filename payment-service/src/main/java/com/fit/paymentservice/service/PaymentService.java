package com.fit.paymentservice.service;

import com.fit.paymentservice.client.CourseClient;
import com.fit.paymentservice.client.EnrollmentClient;
import com.fit.paymentservice.constant.CourseStatus;
import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.EnrollRequest;
import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.dto.response.CourseInfoResponse;
import com.fit.paymentservice.dto.response.PaymentResponse;
import com.fit.paymentservice.entity.Payment;
import com.fit.paymentservice.repository.PaymentGateway;
import com.fit.paymentservice.repository.PaymentRepository;
import feign.FeignException;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
//  private final RestTemplate restTemplate;
    private final CourseClient courseClient;
    private final EnrollmentClient enrollmentClient;
    private final PaymentGateway fakePaymentGateway;
    private final PaymentGateway vnPayGateway;

//    @Value("${payment-service.enrollment-service-url}")
//    private String enrollmentServiceUrl;

    private final String hashSecret;

    public PaymentService(PaymentRepository paymentRepository,
                          CourseClient courseClient,
//                          RestTemplate restTemplate,
                          @Qualifier("fakePayment") PaymentGateway fakePaymentGateway,
                          @Qualifier("vnPay") PaymentGateway vnPayGateway,
                          EnrollmentClient enrollmentClient
                          ) {
        Dotenv dotenv = Dotenv.load();
        this.paymentRepository = paymentRepository;
        this.courseClient = courseClient;
//        this.restTemplate = restTemplate;
        this.fakePaymentGateway = fakePaymentGateway;
        this.vnPayGateway = vnPayGateway;
        this.enrollmentClient = enrollmentClient;
        this.hashSecret = dotenv.get("VNPAY_HASH_SECRET");
    }

    // Tạo phương thức thanh toán
    public PaymentResponse makePayment(PaymentRequest request) {

        String txnRef = UUID.randomUUID().toString().replaceAll("-", "");
        request.setTxnRef(txnRef);

        // Kiểm tra course tồn tại và publish
        CourseInfoResponse course;
        try {
            course = courseClient.getCourseById(request.getCourseId());
        } catch (FeignException.NotFound e) {
            throw new RuntimeException("Course does not exist");
        }
        if (course == null) throw new RuntimeException("Course does not exist");
        if (course.getStatus() != CourseStatus.PUBLISHED)
            throw new RuntimeException("Course is not published yet");

        // Chia gateway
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

        // Thực hiện thanh toán, gateway sẽ trả redirectUrl
        PaymentStatus status = gateway.pay(request);

        Payment payment = Payment.builder()
                .userId(request.getUserId())
                .courseId(request.getCourseId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .paymentMethod(request.getPaymentMethod())
                .status(status)
                .redirectUrl(request.getRedirectUrl())
                .txnRef(txnRef)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        paymentRepository.save(payment);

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

    public ResponseEntity<String> handleVNPayCallback(Map<String,String> params) {
        try {
            // Lấy vnp_SecureHash và xóa khỏi map
            String vnpSecureHash = params.remove("vnp_SecureHash");

            // Sắp xếp các key alphabet, build hashData
            List<String> fieldNames = new ArrayList<>(params.keySet());
            Collections.sort(fieldNames);
            StringBuilder hashData = new StringBuilder();
            for (String fieldName : fieldNames) {
                if (hashData.length() > 0) hashData.append("&");
                hashData.append(fieldName).append("=").append(params.get(fieldName));
            }

            // Tính hash HMAC SHA512
            String calculatedHash = hmacSHA512(hashSecret, hashData.toString());

            // So sánh chữ ký
            if (!calculatedHash.equalsIgnoreCase(vnpSecureHash)) {
                return ResponseEntity.badRequest().body("Invalid signature");
            }

            // Lấy txnRef và tìm Payment
            String txnRef = params.get("vnp_TxnRef");
            Payment payment = paymentRepository.findByTxnRef(txnRef)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // Cập nhật status
            String rspCode = params.get("vnp_ResponseCode");
            if ("00".equals(rspCode)) {
                payment.setStatus(PaymentStatus.SUCCESS);

                // Gọi enrollment-service
                try {
                    // Lấy thông tin course từ courseClient
                    CourseInfoResponse course = courseClient.getCourseById(payment.getCourseId());

                    enrollmentClient.createEnrollment(
                            payment.getUserId(),
                            payment.getCourseId(),
                            course.getTitle(),
                            course.getDescription(),
                            course.getThumbnailUrl(),
                            course.getPrice(),
                            payment.getId(),
                            payment.getAmount(),
                            payment.getCurrency()
                    );

                } catch (Exception ex) {
                    ex.printStackTrace();
                    return ResponseEntity.status(500).body("Payment success but enrollment failed");
                }
            } else {
                payment.setStatus(PaymentStatus.FAILED);
            }
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            return ResponseEntity.ok("Payment processed: " + payment.getStatus());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Internal server error");
        }
    }

    // Hàm HMAC SHA512
    private String hmacSHA512(String key, String data) throws Exception {
        Mac hmac = Mac.getInstance("HmacSHA512");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
        hmac.init(secretKey);
        byte[] bytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder hash = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hash.append("0");
            hash.append(hex);
        }
        return hash.toString();
    }


    // Lấy tất cả payment
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

}
