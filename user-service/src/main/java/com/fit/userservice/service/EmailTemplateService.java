package com.fit.userservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailTemplateService {
    
    @Autowired
    private TemplateEngine templateEngine;
    
    /**
     * Tạo nội dung HTML cho email OTP từ template
     * 
     * @param otp Mã OTP
     * @param email Email nhận
     * @return Nội dung HTML của email
     */
    public String generateOtpEmailContent(String otp, String email) {
        Context context = new Context();
        
        // Thêm các biến vào context
        context.setVariable("otp", otp);
        context.setVariable("email", email);
        
        // Định dạng thời gian hiện tại
        LocalDateTime now = LocalDateTime.now();
        String currentDate = now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String currentTime = now.format(DateTimeFormatter.ofPattern("HH:mm"));
        
        context.setVariable("currentDate", currentDate);
        context.setVariable("currentTime", currentTime);
        
        // Xử lý template và trả về HTML
        return templateEngine.process("email/otp-verification", context);
    }
}