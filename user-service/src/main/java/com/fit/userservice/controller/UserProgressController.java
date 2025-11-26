package com.fit.userservice.controller;

import com.fit.userservice.dto.UserProgressDTO;
import com.fit.userservice.dto.request.ApiResponse;
import com.fit.userservice.dto.response.ActiveUsersResponseDTO;
import com.fit.userservice.dto.response.RetentionRateDTO;
import com.fit.userservice.dto.response.UserGrowthStatsDTO;
import com.fit.userservice.service.UserProgressService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/user-service/api/progress")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserProgressController {
    UserProgressService userProgressService;

    @GetMapping("/{userId}")
    public ApiResponse<UserProgressDTO> getUserProgress(@PathVariable UUID userId) {
        return ApiResponse.<UserProgressDTO>builder()
                .result(userProgressService.getUserProgress(userId))
                .build();
    }

    /**
     * API lấy danh sách học viên hoạt động trong khoảng thời gian
     * GET /user-service/api/progress/active-users?startDate=2025-10-25&endDate=2025-11-25
     */
    @GetMapping("/active-users")
    public ApiResponse<ActiveUsersResponseDTO> getActiveUsers(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Getting active users from {} to {}", startDate, endDate);
        
        return ApiResponse.<ActiveUsersResponseDTO>builder()
                .result(userProgressService.getActiveUsersInPeriod(startDate, endDate))
                .build();
    }

    /**
     * API thống kê số lượng học viên tăng trong khoảng thời gian
     * GET /user-service/api/progress/growth-stats?startDate=2025-10-25&endDate=2025-11-25
     */
    @GetMapping("/growth-stats")
    public ApiResponse<UserGrowthStatsDTO> getUserGrowthStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Getting user growth stats from {} to {}", startDate, endDate);
        
        return ApiResponse.<UserGrowthStatsDTO>builder()
                .result(userProgressService.getUserGrowthStats(startDate, endDate))
                .build();
    }

    /**
     * API tính tỷ lệ giữ chân học viên trong khoảng thời gian (mặc định 1 tuần)
     * GET /user-service/api/progress/retention-rate?weeks=1
     */
    @GetMapping("/retention-rate")
    public ApiResponse<RetentionRateDTO> getRetentionRate(
            @RequestParam(defaultValue = "1") int weeks) {
        
        log.info("Getting retention rate for {} weeks", weeks);
        
        return ApiResponse.<RetentionRateDTO>builder()
                .result(userProgressService.getRetentionRate(weeks))
                .build();
    }
}

