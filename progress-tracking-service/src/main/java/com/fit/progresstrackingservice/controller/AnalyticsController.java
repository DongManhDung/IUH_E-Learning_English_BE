package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.dto.response.OverallStatsResponse;
import com.fit.progresstrackingservice.dto.response.ProgressReportResponse;
import com.fit.progresstrackingservice.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Controller để cung cấp Analytics và Reporting APIs
 * Chức năng chính: thống kê tổng quan, báo cáo tiến độ, insights và recommendations
 */
@RestController
@RequestMapping("/progress-tracking/api/analytics")
@RequiredArgsConstructor
@Slf4j
public class AnalyticsController {
    
    private final AnalyticsService analyticsService;
    
    /**
     * Lấy thống kê tổng quan của user
     * GET /progress-tracking/api/analytics/user/{userId}/overall-stats
     */
    @GetMapping("/user/{userId}/overall-stats")
    public ResponseEntity<ApiResponse<OverallStatsResponse>> getOverallStats(
            @PathVariable String userId) {
        
        try {
            log.info("Lấy thống kê tổng quan cho user: {}", userId);
            
            OverallStatsResponse stats = analyticsService.generateOverallStats(userId);
            
            return ResponseEntity.ok(ApiResponse.success(stats, 
                    "Lấy thống kê tổng quan thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy overall stats cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thống kê tổng quan"));
        }
    }
    
    /**
     * Tạo báo cáo tiến độ theo thời gian
     * GET /progress-tracking/api/analytics/user/{userId}/progress-report
     */
    @GetMapping("/user/{userId}/progress-report")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> getProgressReport(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "daily") String period) {
        
        try {
            log.info("Tạo báo cáo tiến độ cho user {} từ {} đến {}", userId, startDate, endDate);
            
            // Validate date range
            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Ngày bắt đầu không được sau ngày kết thúc"));
            }
            
            // Limit report period (tối đa 90 ngày để tránh performance issues)
            if (endDate.toEpochDay() - startDate.toEpochDay() > 90) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Khoảng thời gian báo cáo không được quá 90 ngày"));
            }
            
            ProgressReportResponse report = analyticsService.generateProgressReport(userId, startDate, endDate, period);
            
            return ResponseEntity.ok(ApiResponse.success(report, 
                    "Tạo báo cáo tiến độ thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi tạo progress report cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể tạo báo cáo tiến độ"));
        }
    }
    
    /**
     * Lấy báo cáo tiến độ tuần này
     * GET /progress-tracking/api/analytics/user/{userId}/weekly-report
     */
    @GetMapping("/user/{userId}/weekly-report")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> getWeeklyReport(
            @PathVariable String userId) {
        
        try {
            LocalDate today = LocalDate.now();
            LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);
            LocalDate endOfWeek = startOfWeek.plusDays(6);
            
            ProgressReportResponse report = analyticsService.generateProgressReport(userId, startOfWeek, endOfWeek, "weekly");
            
            return ResponseEntity.ok(ApiResponse.success(report, 
                    "Lấy báo cáo tuần này thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy weekly report cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy báo cáo tuần"));
        }
    }
    
    /**
     * Lấy báo cáo tiến độ tháng này
     * GET /progress-tracking/api/analytics/user/{userId}/monthly-report
     */
    @GetMapping("/user/{userId}/monthly-report")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> getMonthlyReport(
            @PathVariable String userId) {
        
        try {
            LocalDate today = LocalDate.now();
            LocalDate startOfMonth = today.withDayOfMonth(1);
            LocalDate endOfMonth = today.withDayOfMonth(today.lengthOfMonth());
            
            ProgressReportResponse report = analyticsService.generateProgressReport(userId, startOfMonth, endOfMonth, "monthly");
            
            return ResponseEntity.ok(ApiResponse.success(report, 
                    "Lấy báo cáo tháng này thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy monthly report cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy báo cáo tháng"));
        }
    }
    
    /**
     * Lấy insights và recommendations cho user
     * GET /progress-tracking/api/analytics/user/{userId}/insights
     */
    @GetMapping("/user/{userId}/insights")
    public ResponseEntity<ApiResponse<UserInsightsDTO>> getUserInsights(
            @PathVariable String userId) {
        
        try {
            log.info("Tạo insights cho user: {}", userId);
            
            OverallStatsResponse stats = analyticsService.generateOverallStats(userId);
            
            // Tạo insights từ overall stats
            UserInsightsDTO insights = generateInsightsFromStats(userId, stats);
            
            return ResponseEntity.ok(ApiResponse.success(insights, 
                    "Lấy insights thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi tạo insights cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể tạo insights"));
        }
    }
    
    /**
     * Tạo insights từ overall stats
     */
    private UserInsightsDTO generateInsightsFromStats(String userId, OverallStatsResponse stats) {
        
        // Xác định skill mạnh nhất và yếu nhất
        String strongestSkill = determineStrongestSkill(stats);
        String weakestSkill = determineWeakestSkill(stats);
        
        // Tạo recommendations
        java.util.List<String> recommendations = generateSmartRecommendations(stats);
        
        // Tạo motivational insights
        String motivationalMessage = generateMotivationalInsight(stats);
        
        // Tính progress level
        String progressLevel = calculateProgressLevel(stats);
        
        return UserInsightsDTO.builder()
                .userId(userId)
                .strongestSkill(strongestSkill)
                .weakestSkill(weakestSkill)
                .progressLevel(progressLevel)
                .improvementTrend(stats.getImprovementTrend())
                .motivationalMessage(motivationalMessage)
                .recommendations(recommendations)
                .totalStudyHours(stats.getTotalStudyTimeSeconds() / 3600.0) // convert to hours
                .consistencyScore(calculateConsistencyScore(stats))
                .build();
    }
    
    /**
     * Xác định skill mạnh nhất
     */
    private String determineStrongestSkill(OverallStatsResponse stats) {
        double maxScore = 0;
        String strongest = "practicing";
        
        if (stats.getListeningStats().getAverageScore() > maxScore) {
            maxScore = stats.getListeningStats().getAverageScore();
            strongest = "listening";
        }
        if (stats.getSpeakingStats().getAverageScore() > maxScore) {
            maxScore = stats.getSpeakingStats().getAverageScore();
            strongest = "speaking";
        }
        if (stats.getWritingStats().getAverageScore() > maxScore) {
            maxScore = stats.getWritingStats().getAverageScore();
            strongest = "writing";
        }
        if (stats.getReadingStats().getAverageScore() > maxScore) {
            maxScore = stats.getReadingStats().getAverageScore();
            strongest = "reading";
        }
        if (stats.getPracticingStats().getAverageScore() > maxScore) {
            strongest = "practicing";
        }
        
        return strongest;
    }
    
    /**
     * Xác định skill yếu nhất
     */
    private String determineWeakestSkill(OverallStatsResponse stats) {
        double minScore = Double.MAX_VALUE;
        String weakest = "practicing";
        
        if (stats.getListeningStats().getAverageScore() < minScore && stats.getListeningStats().getAverageScore() > 0) {
            minScore = stats.getListeningStats().getAverageScore();
            weakest = "listening";
        }
        if (stats.getSpeakingStats().getAverageScore() < minScore && stats.getSpeakingStats().getAverageScore() > 0) {
            minScore = stats.getSpeakingStats().getAverageScore();
            weakest = "speaking";
        }
        if (stats.getWritingStats().getAverageScore() < minScore && stats.getWritingStats().getAverageScore() > 0) {
            minScore = stats.getWritingStats().getAverageScore();
            weakest = "writing";
        }
        if (stats.getReadingStats().getAverageScore() < minScore && stats.getReadingStats().getAverageScore() > 0) {
            minScore = stats.getReadingStats().getAverageScore();
            weakest = "reading";
        }
        if (stats.getPracticingStats().getAverageScore() < minScore && stats.getPracticingStats().getAverageScore() > 0) {
            weakest = "practicing";
        }
        
        return weakest;
    }
    
    /**
     * Tạo smart recommendations
     */
    private java.util.List<String> generateSmartRecommendations(OverallStatsResponse stats) {
        java.util.List<String> recommendations = new java.util.ArrayList<>();
        
        if (stats.getOverallAccuracy() < 70) {
            recommendations.add("Tập trung vào việc làm chậm và chính xác hơn thay vì làm nhanh");
        }
        
        if (stats.getCurrentStreak() < 7) {
            recommendations.add("Hãy tạo thói quen học đều đặn mỗi ngày để xây dựng streak");
        }
        
        if (stats.getImprovementTrend() < 0) {
            recommendations.add("Thử thay đổi phương pháp học tập để cải thiện hiệu quả");
        }
        
        recommendations.add("Cân bằng thời gian giữa các skills để phát triển toàn diện");
        
        return recommendations;
    }
    
    /**
     * Tạo motivational insight
     */
    private String generateMotivationalInsight(OverallStatsResponse stats) {
        if (stats.getImprovementTrend() > 5) {
            return "Tuyệt vời! Bạn đang cải thiện rất nhanh. Hãy duy trì momentum này!";
        } else if (stats.getImprovementTrend() > 0) {
            return "Bạn đang trên đúng hướng! Mỗi ngày đều có tiến bộ!";
        } else {
            return "Đừng bỏ cuộc! Thành công đến từ sự kiên trì. Hãy tiếp tục cố gắng!";
        }
    }
    
    /**
     * Tính progress level
     */
    private String calculateProgressLevel(OverallStatsResponse stats) {
        double avgAccuracy = stats.getOverallAccuracy();
        Long totalHours = stats.getTotalStudyTimeSeconds() / 3600;
        
        if (avgAccuracy >= 90 && totalHours >= 100) {
            return "Expert";
        } else if (avgAccuracy >= 80 && totalHours >= 50) {
            return "Advanced";
        } else if (avgAccuracy >= 70 && totalHours >= 20) {
            return "Intermediate";
        } else if (avgAccuracy >= 60 && totalHours >= 5) {
            return "Elementary";
        } else {
            return "Beginner";
        }
    }
    
    /**
     * Tính consistency score
     */
    private Double calculateConsistencyScore(OverallStatsResponse stats) {
        // Logic đơn giản dựa trên streak
        double streakScore = Math.min(100.0, stats.getCurrentStreak() * 10.0); // 10 points per day
        return streakScore;
    }
    
    /**
     * DTO cho User Insights
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UserInsightsDTO {
        private String userId;
        private String strongestSkill; // skill mạnh nhất
        private String weakestSkill; // skill yếu nhất cần cải thiện
        private String progressLevel; // Beginner, Elementary, Intermediate, Advanced, Expert
        private Double improvementTrend; // xu hướng cải thiện
        private String motivationalMessage; // lời động viên
        private java.util.List<String> recommendations; // danh sách khuyến nghị
        private Double totalStudyHours; // tổng giờ học
        private Double consistencyScore; // điểm consistency (0-100)
    }
}