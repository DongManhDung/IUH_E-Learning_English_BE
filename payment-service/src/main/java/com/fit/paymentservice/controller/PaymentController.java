package com.fit.paymentservice.controller;

import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.dto.response.PaymentResponse;
import com.fit.paymentservice.entity.Payment;
import com.fit.paymentservice.repository.PaymentRepository;
import com.fit.paymentservice.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
@Slf4j
@RestController
@RequestMapping("/payment-service/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;

    // Tạo phương thức thanh toán 1 khóa học
    @PostMapping("/make-payment")
    public ResponseEntity<PaymentResponse> makePayment(HttpServletRequest req, @RequestBody PaymentRequest request) {
        String clientIp = req.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty()) {
            clientIp = req.getRemoteAddr();
        }

        // Trường hợp qua proxy thì lấy IP đầu tiên
        if (clientIp.contains(",")) {
            clientIp = clientIp.split(",")[0].trim();
        }
        log.info("Client IPv4 address: {}", clientIp);

        if (clientIp!=null && !clientIp.isEmpty()) {
         request.setIpAddress(clientIp);
        }

        return ResponseEntity.ok(paymentService.makePayment(request));
    }

    // Lấy danh sách payment theo userId
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Payment>> getPaymentsByUser(@PathVariable("userId") UUID userId) {
        return ResponseEntity.ok(paymentRepository.findByUserId(userId));
    }

    // Lấy danh sách payment theo courseId
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Payment>> getPaymentsByCourse(@PathVariable("courseId") UUID courseId) {
        return ResponseEntity.ok(paymentRepository.findByCourseId(courseId));
    }

    // Lấy tất cả payment
    @GetMapping("/all")
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentRepository.findAll());
    }

    // Thanh toán callback từ VNPay gateway (Tự động gọi khi thanh toán xong)
    // Redirect to frontend by default
    @GetMapping("/vnpay/callback")
    public ResponseEntity<Void> vnpayCallback(@RequestParam Map<String,String> params) {
        return paymentService.handleVNPayCallback(params);
    }

    // API response callback (for backward compatibility or API clients)
    @GetMapping("/vnpay/callback/api")
    public ResponseEntity<String> vnpayCallbackApi(@RequestParam Map<String,String> params) {
        return paymentService.handleVNPayCallbackApi(params);
    }

    // Thanh toán callback từ Momo gateway (Tự động thông báo thành công/thất bại khi thanh toán xong)
    @GetMapping("/momo/callback")
    public ResponseEntity<String> momoReturn(@RequestParam Map<String, String> params) {
        return paymentService.handleMoMoReturn(params);
    }

    // Tự động thêm khóa học vừa thanh toán thành công vào enrollment-service
    @PostMapping("/momo/ipn")
    public ResponseEntity<String> momoIPN(@RequestBody Map<String, Object> payload) {
        return paymentService.handleMoMoIPN(payload);
    }
}
