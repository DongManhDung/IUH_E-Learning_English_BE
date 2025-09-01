package com.fit.userservice.configuration;

import com.fit.userservice.service.OtpEmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class OtpCleanupScheduler {
    
    private final OtpEmailService otpEmailService;
    
    // Chạy mỗi 10 phút để dọn dẹp OTP hết hạn
    @Scheduled(fixedRate = 600000) // 10 phút = 600,000 ms
    public void cleanupExpiredOtps() {
        log.debug("Running OTP cleanup task...");
        otpEmailService.cleanupExpiredOtps();
    }
}
