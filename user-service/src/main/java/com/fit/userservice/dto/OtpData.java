package com.fit.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class OtpData {
    private String otp;
    private LocalDateTime expiryTime;
    
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryTime);
    }
}
