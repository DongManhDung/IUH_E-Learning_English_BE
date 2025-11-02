package com.fit.userservice.service;

import com.fit.userservice.dto.OtpData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpEmailService {
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private EmailTemplateService emailTemplateService;
    
    // Map để lưu trữ OTP theo email với thời gian hết hạn
    private final ConcurrentHashMap<String, OtpData> otpStorage = new ConcurrentHashMap<>();

    /**
     * Gửi email OTP sử dụng template HTML
     * 
     * @param toEmail Email người nhận
     * @param otp Mã OTP
     */
    public void sendOtpEmail(String toEmail, String otp) {
        // Lưu OTP với thời gian hết hạn 5 phút
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(5);
        otpStorage.put(toEmail, new OtpData(otp, expiryTime));
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom("noreply@iuhelearning.com");
            helper.setTo(toEmail);
            helper.setSubject("Mã xác thực OTP - IUH E-Learning");
            
            // Sử dụng template service để tạo nội dung HTML
            String htmlContent = emailTemplateService.generateOtpEmailContent(otp, toEmail);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi gửi email: " + e.getMessage(), e);
        }
    }
    
    /**
     * Xác minh mã OTP
     * 
     * @param email Email cần xác minh
     * @param otp Mã OTP cần kiểm tra
     * @return true nếu OTP hợp lệ, false nếu không
     */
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
    
    /**
     * Kiểm tra OTP có hết hạn không
     * 
     * @param email Email cần kiểm tra
     * @return true nếu hết hạn hoặc không tồn tại, false nếu còn hiệu lực
     */
    public boolean isOtpExpired(String email) {
        OtpData otpData = otpStorage.get(email);
        if (otpData == null) {
            return true; // Không có OTP
        }
        return otpData.isExpired();
    }
    
    /**
     * Phương thức để dọn dẹp OTP hết hạn (có thể chạy tự động)
     */
    public void cleanupExpiredOtps() {
        otpStorage.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
}