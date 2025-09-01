package com.fit.userservice.controller;

import com.fit.userservice.dto.request.ApiResponse;
import com.fit.userservice.dto.request.VerifyOtpRequest;
import com.fit.userservice.service.OtpEmailService;
import com.fit.userservice.utils.Otpgener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user-service/api/mail")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class MailController {
    @Autowired
    private OtpEmailService otpEmailService;

    @GetMapping("/sendOtp")
    public ApiResponse<Map<String, String>> sendOtp(@RequestParam String email) {
        try {
            String otp = Otpgener.generateOtp();
            otpEmailService.sendOtpEmail(email, otp);
            
            Map<String, String> result = new HashMap<>();
            result.put("message", "OTP đã gửi tới email: " + email);
            result.put("email", email);
            result.put("otp", otp); // Chỉ để test, production nên bỏ
            result.put("expiryMinutes", "5");
            
            return ApiResponse.<Map<String, String>>builder()
                    .result(result)
                    .build();
        } catch (Exception e) {
            log.error("Error sending OTP to email: " + email, e);
            throw new RuntimeException("Không thể gửi OTP. Vui lòng thử lại sau.");
        }
    }
    
    @PostMapping("/verifyOtp")
    public ApiResponse<Map<String, Object>> verifyOtp(@RequestBody VerifyOtpRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean isValid = otpEmailService.verifyOtp(request.getEmail(), request.getOtp());
            
            result.put("email", request.getEmail());
            result.put("isValid", isValid);
            
            if (isValid) {
                result.put("message", "OTP hợp lệ");
            } else {
                if (otpEmailService.isOtpExpired(request.getEmail())) {
                    result.put("message", "OTP đã hết hạn (quá 5 phút)");
                } else {
                    result.put("message", "OTP không đúng hoặc không tồn tại");
                }
            }
            
            return ApiResponse.<Map<String, Object>>builder()
                    .result(result)
                    .build();
        } catch (Exception e) {
            log.error("Error verifying OTP for email: " + request.getEmail(), e);
            throw new RuntimeException("Lỗi xác thực OTP. Vui lòng thử lại.");
        }
    }
}
