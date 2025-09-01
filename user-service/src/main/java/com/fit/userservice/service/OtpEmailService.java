package com.fit.userservice.service;

import com.fit.userservice.dto.OtpData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpEmailService {
    @Autowired
    private JavaMailSender mailSender;
    
    // Map để lưu trữ OTP theo email với thời gian hết hạn
    private final ConcurrentHashMap<String, OtpData> otpStorage = new ConcurrentHashMap<>();

    public void sendOtpEmail(String toEmail, String otp) {
        // Lưu OTP với thời gian hết hạn 5 phút
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(5);
        otpStorage.put(toEmail, new OtpData(otp, expiryTime));
        
        // Gửi email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Your OTP Code");
        message.setText("Mã OTP của bạn là: " + otp + "\nCó hiệu lực trong 5 phút.");
        mailSender.send(message);
    }
    
    public boolean verifyOtp(String email, String otp) {
        OtpData otpData = otpStorage.get(email);
        
        // Kiểm tra OTP có tồn tại không
        if (otpData == null) {
            return false;
        }
        
        // Kiểm tra OTP có hết hạn không
        if (otpData.isExpired()) {
            otpStorage.remove(email); // Xóa OTP đã hết hạn
            return false;
        }
        
        // Kiểm tra OTP có đúng không
        boolean isValid = otp.equals(otpData.getOtp());
        
        // Nếu OTP đúng, xóa nó khỏi storage (chỉ sử dụng 1 lần)
        if (isValid) {
            otpStorage.remove(email);
        }
        
        return isValid;
    }
    
    public boolean isOtpExpired(String email) {
        OtpData otpData = otpStorage.get(email);
        if (otpData == null) {
            return true; // Không có OTP
        }
        return otpData.isExpired();
    }
    
    // Phương thức để dọn dẹp OTP hết hạn (tự động chạy)
    public void cleanupExpiredOtps() {
        otpStorage.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
}
