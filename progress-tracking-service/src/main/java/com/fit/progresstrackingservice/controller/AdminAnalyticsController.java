package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.response.*;
import com.fit.progresstrackingservice.service.AdminAnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Controller cung cấp Analytics APIs cho Admin Dashboard
 * Yêu cầu role ADMIN để truy cập
 */
@RestController
@RequestMapping("/progress-tracking-service/api/admin/analytics")
@RequiredArgsConstructor
@Slf4j
public class AdminAnalyticsController {
    
    private final AdminAnalyticsService adminAnalyticsService;
    
    /**
     * Lấy tổng quan hệ thống (System Overview)
     * GET /progress-tracking-service/api/admin/analytics/system-overview
     * 
     * Trả về:
     * - Tổng số users, active users (today/week/month)
     * - Tổng số sessions, study time
     * - Phân bố theo skill
     * - Top performers
     * - Daily activity trend (30 ngày)
     */
    @GetMapping("/system-overview")

    public ResponseEntity<ApiResponse<SystemOverviewDTO>> getSystemOverview() {
        try {
            log.info("Admin requesting system overview");
            
            SystemOverviewDTO overview = adminAnalyticsService.getSystemOverview();
            
            return ResponseEntity.ok(ApiResponse.success(overview, 
                    "Lấy tổng quan hệ thống thành công"));
                    
        } catch (Exception e) {
            log.error("Error getting system overview: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy tổng quan hệ thống"));
        }
    }
    
    /**
     * Lấy thống kê hoạt động theo khoảng thời gian
     * GET /progress-tracking-service/api/admin/analytics/activity-stats
     * 
     * Query params:
     * - startDate: ngày bắt đầu (YYYY-MM-DD)
     * - endDate: ngày kết thúc (YYYY-MM-DD)
     * 
     * Trả về:
     * - Tổng sessions, study time theo skill
     * - Growth rate
     * - Phân bố theo level
     */
    @GetMapping("/activity-stats")
    public ResponseEntity<ApiResponse<ActivityStatsDTO>> getActivityStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            log.info("Admin requesting activity stats from {} to {}", startDate, endDate);
            
            // Validate date range
            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Ngày bắt đầu không được sau ngày kết thúc"));
            }
            
            // Limit to 90 days
            if (endDate.toEpochDay() - startDate.toEpochDay() > 90) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Khoảng thời gian không được quá 90 ngày"));
            }
            
            ActivityStatsDTO stats = adminAnalyticsService.getActivityStats(startDate, endDate);
            
            return ResponseEntity.ok(ApiResponse.success(stats, 
                    "Lấy thống kê hoạt động thành công"));
                    
        } catch (Exception e) {
            log.error("Error getting activity stats: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thống kê hoạt động"));
        }
    }
    
    /**
     * Lấy thống kê engagement của người dùng
     * GET /progress-tracking-service/api/admin/analytics/user-engagement
     * 
     * Trả về:
     * - DAU/WAU/MAU rates
     * - Retention rates (D1/D7/D30)
     * - Engagement levels (high/moderate/low/inactive)
     * - Average metrics per user
     */
    @GetMapping("/user-engagement")
    public ResponseEntity<ApiResponse<UserEngagementDTO>> getUserEngagement() {
        try {
            log.info("Admin requesting user engagement metrics");
            
            UserEngagementDTO engagement = adminAnalyticsService.getUserEngagement();
            
            return ResponseEntity.ok(ApiResponse.success(engagement, 
                    "Lấy thống kê engagement thành công"));
                    
        } catch (Exception e) {
            log.error("Error getting user engagement: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thống kê engagement"));
        }
    }
    
    /**
     * Lấy phân bố kỹ năng trong hệ thống
     * GET /progress-tracking-service/api/admin/analytics/skill-distribution
     * 
     * Trả về phân bố sessions, study time, accuracy theo từng skill
     */
    @GetMapping("/skill-distribution")
    public ResponseEntity<ApiResponse<SkillDistributionDTO>> getSkillDistribution() {
        try {
            log.info("Admin requesting skill distribution");
            
            // Get from system overview
            SystemOverviewDTO overview = adminAnalyticsService.getSystemOverview();
            
            return ResponseEntity.ok(ApiResponse.success(overview.getSkillDistribution(), 
                    "Lấy phân bố kỹ năng thành công"));
                    
        } catch (Exception e) {
            log.error("Error getting skill distribution: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy phân bố kỹ năng"));
        }
    }
    
    /**
     * Lấy xu hướng hoạt động hàng ngày (30 ngày gần nhất)
     * GET /progress-tracking-service/api/admin/analytics/daily-trend
     * 
     * Trả về daily activity cho 30 ngày gần nhất
     */
    @GetMapping("/daily-trend")
    public ResponseEntity<ApiResponse<java.util.List<DailyActivityDTO>>> getDailyTrend(
            @RequestParam(defaultValue = "30") int days) {
        
        try {
            log.info("Admin requesting daily trend for {} days", days);
            
            if (days > 90) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Số ngày không được quá 90"));
            }
            
            SystemOverviewDTO overview = adminAnalyticsService.getSystemOverview();
            
            return ResponseEntity.ok(ApiResponse.success(overview.getDailyActivityTrend(), 
                    "Lấy xu hướng hàng ngày thành công"));
                    
        } catch (Exception e) {
            log.error("Error getting daily trend: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy xu hướng hàng ngày"));
        }
    }
    
    /**
     * Lấy thống kê tổng hợp nhanh (Quick Stats)
     * GET /progress-tracking-service/api/admin/analytics/quick-stats
     * 
     * Trả về các metrics quan trọng nhất cho dashboard overview
     */
    @GetMapping("/quick-stats")
    public ResponseEntity<ApiResponse<QuickStatsDTO>> getQuickStats() {
        try {
            log.info("Admin requesting quick stats");
            
            SystemOverviewDTO overview = adminAnalyticsService.getSystemOverview();
            
            QuickStatsDTO quickStats = QuickStatsDTO.builder()
                    .totalUsers(overview.getTotalUsers())
                    .activeUsersToday(overview.getActiveUsersToday())
                    .totalSessionsToday(overview.getSessionsCompletedToday())
                    .totalStudyTimeToday(overview.getStudyTimeToday())
                    .activeUsersThisWeek(overview.getActiveUsersThisWeek())
                    .sessionsThisWeek(overview.getSessionsCompletedThisWeek())
                    .studyTimeThisWeek(overview.getStudyTimeThisWeek())
                    .activeUsersThisMonth(overview.getActiveUsersThisMonth())
                    .sessionsThisMonth(overview.getSessionsCompletedThisMonth())
                    .studyTimeThisMonth(overview.getStudyTimeThisMonth())
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success(quickStats, 
                    "Lấy quick stats thành công"));
                    
        } catch (Exception e) {
            log.error("Error getting quick stats: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy quick stats"));
        }
    }
}
