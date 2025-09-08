package com.fit.paymentservice.controller;

import com.fit.paymentservice.dto.request.PaymentRequest;
import com.fit.paymentservice.dto.response.PaymentResponse;
import com.fit.paymentservice.entity.Payment;
import com.fit.paymentservice.repository.PaymentRepository;
import com.fit.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
    public ResponseEntity<List<Payment>> getPaymentsByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(paymentRepository.findByUserId(userId));
    }

    // Lấy danh sách payment theo courseId
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Payment>> getPaymentsByCourse(@PathVariable UUID courseId) {
        return ResponseEntity.ok(paymentRepository.findByCourseId(courseId));
    }
}
