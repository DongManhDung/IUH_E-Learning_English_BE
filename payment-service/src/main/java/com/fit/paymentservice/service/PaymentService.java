package com.fit.paymentservice.service;

import com.fit.paymentservice.client.CourseClient;
import com.fit.paymentservice.client.EnrollmentClient;
import com.fit.paymentservice.constant.CourseStatus;
import com.fit.paymentservice.constant.PaymentMethod;
import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.EnrollRequest;
import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.dto.response.CourseInfoResponse;
import com.fit.paymentservice.dto.response.PaymentResponse;
import com.fit.paymentservice.entity.Payment;
import com.fit.paymentservice.repository.PaymentGateway;
import com.fit.paymentservice.repository.PaymentRepository;
import com.fit.paymentservice.service.gateway.MomoGateway;
import feign.FeignException;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    private final MomoGateway momoGateway;

//    @Value("${payment-service.enrollment-service-url}")
//    private String enrollmentServiceUrl;

    private final String hashSecret;
    private final String frontendUrl="http://localhost:3000";

    public PaymentService(PaymentRepository paymentRepository,
                          CourseClient courseClient,
//                          RestTemplate restTemplate,
                          @Qualifier("fakePayment") PaymentGateway fakePaymentGateway,
                          @Qualifier("vnPay") PaymentGateway vnPayGateway,
                          @Qualifier("momo") MomoGateway momoGateway,
                          EnrollmentClient enrollmentClient
                          ) {
        Dotenv dotenv = Dotenv.load();
        this.paymentRepository = paymentRepository;
        this.courseClient = courseClient;
//        this.restTemplate = restTemplate;
        this.fakePaymentGateway = fakePaymentGateway;
        this.vnPayGateway = vnPayGateway;
        this.momoGateway = momoGateway;
        this.enrollmentClient = enrollmentClient;
        this.hashSecret = dotenv.get("VNPAY_HASH_SECRET");

    }

    // Tạo phương thức thanh toán
    public PaymentResponse makePayment(PaymentRequest request) {
        // Tạo orderId theo phương thức thanh toán
        String prefix = switch (request.getPaymentMethod()) {
            case FAKE_MOMO -> "MOMO";
            case FAKE_VN_PAY -> "VNPAY";
            default -> "";
        };
        String orderId = prefix.isEmpty()
                ? UUID.randomUUID().toString().replaceAll("-", "")
                : prefix + System.currentTimeMillis();
        request.setOrderId(orderId);
        request.setTxnRef(orderId);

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

        // Chọn gateway
        PaymentGateway gateway;
        switch (request.getPaymentMethod()) {
            case FAKE_CREDIT_CARD, FAKE_BANK_TRANSFER:
                gateway = fakePaymentGateway;
                break;
            case FAKE_VN_PAY:
                gateway = vnPayGateway;
                break;
            case FAKE_MOMO:
                gateway = momoGateway;
                break;
            default:
                throw new RuntimeException("Unsupported payment method");
        }

        // Gửi request thanh toán sang gateway
        PaymentStatus status = gateway.pay(request);

        // Lưu Payment vào DB
        Payment payment = Payment.builder()
                .userId(request.getUserId())
                .courseId(request.getCourseId())
                .orderId(orderId)
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .paymentMethod(request.getPaymentMethod())
                .status(status)
                .redirectUrl(request.getRedirectUrl())
                .txnRef(request.getTxnRef())
                .orderId(request.getOrderId())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        paymentRepository.save(payment);

        // Nếu là FAKE_CREDIT_CARD và thanh toán thành công -> tự động ghi danh
        if (request.getPaymentMethod() == PaymentMethod.FAKE_CREDIT_CARD && status == PaymentStatus.SUCCESS) {
            try {
                enrollmentClient.createEnrollment(
                        payment.getUserId(),
                        payment.getCourseId(),
                        course.getTitle(),
                        course.getDescription(),
                        course.getThumbnailUrl(),
                        course.getPrice(),
                        payment.getId(),
                        payment.getAmount(),
                        payment.getCurrency(),
                        payment.getPaymentMethod()
                );
            } catch (Exception e) {
                e.printStackTrace();
                payment.setStatus(PaymentStatus.FAILED);
                paymentRepository.save(payment);
                throw new RuntimeException("Payment succeeded but enrollment failed");
            }
        }

        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .userId(payment.getUserId())
                .courseId(payment.getCourseId())
                .orderId(orderId)
                .status(payment.getStatus())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .paymentMethod(payment.getPaymentMethod())
                .redirectUrl(payment.getRedirectUrl())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }


    // VNPay callback
    public ResponseEntity<Void> handleVNPayCallback(Map<String,String> params) {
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
                // Redirect to error page
                return ResponseEntity.status(302)
                        .header("Location", frontendUrl + "/payment/error?reason=invalid_signature")
                        .build();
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
                            payment.getCurrency(),
                            payment.getPaymentMethod()
                    );

                    // Redirect to success page with payment info
                    return ResponseEntity.status(302)
                            .header("Location", frontendUrl + "/payment/success?txnRef=" + txnRef + "&courseId=" + payment.getCourseId())
                            .build();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    payment.setStatus(PaymentStatus.SUCCESS); // Payment still successful, but enrollment failed
                    payment.setUpdatedAt(LocalDateTime.now());
                    paymentRepository.save(payment);
                    
                    // Redirect to success page with warning
                    return ResponseEntity.status(302)
                            .header("Location", frontendUrl + "/payment/success?txnRef=" + txnRef + "&warning=enrollment_failed")
                            .build();
                }
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                payment.setUpdatedAt(LocalDateTime.now());
                paymentRepository.save(payment);
                
                // Redirect to failed page
                return ResponseEntity.status(302)
                        .header("Location", frontendUrl + "/payment/failed?txnRef=" + txnRef + "&code=" + rspCode)
                        .build();
            }

//            payment.setUpdatedAt(LocalDateTime.now());
//            paymentRepository.save(payment);
//
//            // Redirect to success page
//            return ResponseEntity.status(302)
//                    .header("Location", frontendUrl + "/payment/success?txnRef=" + txnRef + "&courseId=" + payment.getCourseId())
//                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            // Redirect to error page
            return ResponseEntity.status(302)
                    .header("Location", frontendUrl + "/payment/error?reason=server_error")
                    .build();
        }
    }

    // VNPay callback API (returns JSON response instead of redirect)
    public ResponseEntity<String> handleVNPayCallbackApi(Map<String,String> params) {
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
                            payment.getCurrency(),
                            payment.getPaymentMethod()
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


    // Thanh toán callback từ Momo gateway (Tự động thông báo thành công/thất bại khi thanh toán xong)
    public ResponseEntity<Void> handleMoMoReturn(Map<String, String> params) {
        try {
            String orderId = params.get("orderId");
            String requestId = params.get("requestId");
            String resultCode = params.get("resultCode");

            Payment payment = paymentRepository.findByOrderId(orderId)
                    .orElseGet(() -> paymentRepository.findByTxnRef(requestId)
                            .orElseThrow(() -> new RuntimeException("Payment not found with orderId=" + orderId)));

            if ("0".equals(resultCode)) {
                payment.setStatus(PaymentStatus.SUCCESS);

                // Gọi enrollment-service
                try {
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
                            payment.getCurrency(),
                            payment.getPaymentMethod()
                    );

                    // Redirect to success page with payment info
                    return ResponseEntity.status(302)
                            .header("Location", frontendUrl + "/payment/success?orderId=" + orderId + "&courseId=" + payment.getCourseId())
                            .build();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    payment.setStatus(PaymentStatus.SUCCESS); // Payment still successful, but enrollment failed
                    payment.setUpdatedAt(LocalDateTime.now());
                    paymentRepository.save(payment);
                    
                    // Redirect to success page with warning
                    return ResponseEntity.status(302)
                            .header("Location", frontendUrl + "/payment/success?orderId=" + orderId + "&warning=enrollment_failed")
                            .build();
                }
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                payment.setUpdatedAt(LocalDateTime.now());
                paymentRepository.save(payment);
                
                // Redirect to failed page
                return ResponseEntity.status(302)
                        .header("Location", frontendUrl + "/payment/failed?orderId=" + orderId + "&code=" + resultCode)
                        .build();
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Redirect to error page
            return ResponseEntity.status(302)
                    .header("Location", frontendUrl + "/payment/error?reason=server_error")
                    .build();
        }
    }

    // Tự động tạo IPN thêm khóa học vừa thanh toán thành công vào enrollment-service
    public ResponseEntity<String> handleMoMoIPN(Map<String, Object> payload) {
        try {
            String orderId = (String) payload.get("orderId");
            String requestId = (String) payload.get("requestId");
            String resultCode = String.valueOf(payload.get("resultCode"));
            String signature = (String) payload.get("signature");

            // Build rawSignature đúng theo docs
            String rawSignature = "accessKey=" + momoGateway.getAccessKey()
                    + "&amount=" + payload.get("amount")
                    + "&extraData=" + payload.getOrDefault("extraData", "")
                    + "&message=" + payload.getOrDefault("message", "")
                    + "&orderId=" + orderId
                    + "&orderInfo=" + payload.getOrDefault("orderInfo", "")
                    + "&orderType=" + payload.getOrDefault("orderType", "")
                    + "&partnerCode=" + momoGateway.getPartnerCode()
                    + "&payType=" + payload.getOrDefault("payType", "")
                    + "&requestId=" + requestId
                    + "&responseTime=" + payload.get("responseTime")
                    + "&resultCode=" + resultCode
                    + "&transId=" + payload.get("transId");

            // Verify chữ ký
            String calculatedSig = momoGateway.hmacSHA256(momoGateway.getSecretKey(), rawSignature);
            if (!calculatedSig.equals(signature)) {
                return ResponseEntity.badRequest().body("Invalid MoMo signature");
            }

            // Tìm payment
            Payment payment = paymentRepository.findByOrderId(orderId)
                    .orElseGet(() -> paymentRepository.findByTxnRef(requestId)
                            .orElseThrow(() -> new RuntimeException("Payment not found with orderId=" + orderId)));

            if ("0".equals(resultCode)) {
                payment.setStatus(PaymentStatus.SUCCESS);

                // Gọi enrollment-service
                try {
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
                            payment.getCurrency(),
                            payment.getPaymentMethod()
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

            return ResponseEntity.ok("MoMo IPN processed: " + payment.getStatus());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Internal server error in MoMo IPN");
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
