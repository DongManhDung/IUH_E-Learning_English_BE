package com.fit.paymentservice.controller;

import com.fit.paymentservice.constant.PaymentStatus;
import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.dto.response.PaymentResponse;
import com.fit.paymentservice.entity.Payment;
import com.fit.paymentservice.repository.PaymentRepository;
import com.fit.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/payment-service/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;

    // Tạo phương thức thanh toán 1 khóa học
    @PostMapping("/make-payment")
    public ResponseEntity<PaymentResponse> makePayment(@RequestBody PaymentRequest request) {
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
    @GetMapping("/vnpay/callback")
    public ResponseEntity<String> vnpayCallback(@RequestParam Map<String,String> params) {
        return paymentService.handleVNPayCallback(params);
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
