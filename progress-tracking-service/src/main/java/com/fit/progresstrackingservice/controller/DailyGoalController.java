package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.dto.response.DailyGoalResponse;
import com.fit.progresstrackingservice.dto.response.SkillGoalProgress;
import com.fit.progresstrackingservice.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller để quản lý Daily Goals và Progress Tracking tổng quan
 * Cung cấp endpoints để theo dõi mục tiêu hàng ngày và tiến độ tổng thể
 */
@RestController
@RequestMapping("/progress-tracking/api/daily-goal")
@RequiredArgsConstructor
@Slf4j
public class DailyGoalController {
    
    private final ListeningSessionService listeningSessionService;
    private final SpeakingSessionService speakingSessionService;
    private final WritingSessionService writingSessionService;
    private final ReadingSessionService readingSessionService;
    private final PracticingSessionService practicingSessionService;
    
    /**
     * Lấy thông tin daily goal của user cho ngày cụ thể
     * GET /progress-tracking/api/daily-goal/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<DailyGoalResponse>> getDailyGoal(
            @PathVariable String userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            LocalDate targetDate = date != null ? date : LocalDate.now();
            LocalDateTime startOfDay = targetDate.atStartOfDay();
            LocalDateTime endOfDay = targetDate.atTime(23, 59, 59);
            
            // Lấy dữ liệu từng skill trong ngày
            Map<String, Integer> skillMinutes = calculateSkillMinutes(userId, startOfDay, endOfDay);
            
            // Tính tổng thời gian học trong ngày (phút)
            int totalMinutes = skillMinutes.values().stream()
                    .mapToInt(Integer::intValue)
                    .sum();
            
            // Mục tiêu mặc định (có thể lấy từ user settings sau này)
            int dailyGoalMinutes = 60; // 60 phút mỗi ngày
            int sessionGoal = 5; // 5 sessions mỗi ngày
            double accuracyGoal = 80.0; // 80% accuracy target
            
            // Tính số session hoàn thành trong ngày
            int totalSessions = calculateTotalSessions(userId, startOfDay, endOfDay);
            
            // Tính accuracy trung bình trong ngày
            double currentAccuracy = calculateDayAccuracy(userId, startOfDay, endOfDay);
            
            // Tính completion rates
            double studyTimeCompletionRate = Math.min(100.0, (double) totalMinutes / dailyGoalMinutes * 100);
            double sessionCompletionRate = Math.min(100.0, (double) totalSessions / sessionGoal * 100);
            
            // Kiểm tra mục tiêu đã hoàn thành
            boolean goalAchieved = totalMinutes >= dailyGoalMinutes && 
                                 totalSessions >= sessionGoal && 
                                 currentAccuracy >= accuracyGoal;
            
            // Tính overall completion rate
            double overallCompletion = (studyTimeCompletionRate + sessionCompletionRate + 
                                      (currentAccuracy >= accuracyGoal ? 100.0 : currentAccuracy / accuracyGoal * 100)) / 3;
            
            // Tạo skill progress map
            Map<String, SkillGoalProgress> skillProgress = createSkillProgress(skillMinutes);
            
            // Tạo motivational message
            String motivationalMessage = generateMotivationalMessage(overallCompletion, goalAchieved);
            String nextRecommendation = generateNextRecommendation(skillMinutes, overallCompletion);
            
            DailyGoalResponse response = DailyGoalResponse.builder()
                    .date(targetDate)
                    .studyTimeGoalMinutes(dailyGoalMinutes)
                    .studyTimeCompletedMinutes(totalMinutes)
                    .studyTimeCompletionRate(studyTimeCompletionRate)
                    .sessionGoal(sessionGoal)
                    .sessionCompleted(totalSessions)
                    .sessionCompletionRate(sessionCompletionRate)
                    .accuracyGoal(accuracyGoal)
                    .currentAccuracy(currentAccuracy)
                    .isGoalAchieved(goalAchieved)
                    .overallCompletionRate(overallCompletion)
                    .skillProgress(skillProgress)
                    .motivationalMessage(motivationalMessage)
                    .nextRecommendation(nextRecommendation)
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success(response, 
                    "Lấy thông tin daily goal thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy daily goal cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thông tin daily goal"));
        }
    }
    
    /**
     * Lấy streak học tập của user
     * GET /progress-tracking/api/daily-goal/user/{userId}/streak
     */
    @GetMapping("/user/{userId}/streak")
    public ResponseEntity<ApiResponse<StreakInfoDTO>> getStudyStreak(
            @PathVariable String userId) {
        
        try {
            // Tính current streak và longest streak
            int currentStreak = calculateCurrentStreak(userId);
            int longestStreak = calculateLongestStreak(userId);
            
            StreakInfoDTO streakInfo = StreakInfoDTO.builder()
                    .userId(userId)
                    .currentStreak(currentStreak)
                    .longestStreak(longestStreak)
                    .streakMessage(generateStreakMessage(currentStreak))
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success(streakInfo, 
                    "Lấy thông tin streak thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy streak cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thông tin streak"));
        }
    }
    
    /**
     * Tính thời gian học theo từng skill trong ngày (phút)
     */
    private Map<String, Integer> calculateSkillMinutes(String userId, LocalDateTime startOfDay, LocalDateTime endOfDay) {
        Map<String, Integer> skillMinutes = new HashMap<>();
        
        // Listening
        long listeningSeconds = listeningSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .filter(session -> session.getTimeSpent() != null)
                .mapToLong(session -> session.getTimeSpent())
                .sum();
        skillMinutes.put("listening", (int) (listeningSeconds / 60));
        
        // Speaking
        long speakingSeconds = speakingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .mapToLong(session -> {
                    if (session.getStartTime() != null && session.getCompletedAt() != null) {
                        return java.time.Duration.between(session.getStartTime(), session.getCompletedAt()).getSeconds();
                    }
                    return 0L;
                })
                .sum();
        skillMinutes.put("speaking", (int) (speakingSeconds / 60));
        
        // Writing
        long writingSeconds = writingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .filter(session -> session.getTimeSpentSeconds() != null)
                .mapToLong(session -> session.getTimeSpentSeconds())
                .sum();
        skillMinutes.put("writing", (int) (writingSeconds / 60));
        
        // Reading
        long readingSeconds = readingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .filter(session -> session.getTimeSpent() != null)
                .mapToLong(session -> session.getTimeSpent())
                .sum();
        skillMinutes.put("reading", (int) (readingSeconds / 60));
        
        // Practicing
        long practicingSeconds = practicingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .filter(session -> session.getTimeSpentSeconds() != null)
                .mapToLong(session -> session.getTimeSpentSeconds())
                .sum();
        skillMinutes.put("practicing", (int) (practicingSeconds / 60));
        
        return skillMinutes;
    }
    
    /**
     * Tính tổng số sessions trong ngày
     */
    private int calculateTotalSessions(String userId, LocalDateTime startOfDay, LocalDateTime endOfDay) {
        int totalSessions = 0;
        
        totalSessions += listeningSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).size();
        totalSessions += speakingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).size();
        totalSessions += writingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).size();
        totalSessions += readingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).size();
        totalSessions += practicingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).size();
        
        return totalSessions;
    }
    
    /**
     * Tính accuracy trung bình trong ngày
     */
    private double calculateDayAccuracy(String userId, LocalDateTime startOfDay, LocalDateTime endOfDay) {
        double totalAccuracy = 0;
        int count = 0;
        
        // Listening accuracy
        List<Double> listeningAccuracies = listeningSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .filter(session -> session.getAccuracyPercent() != null)
                .map(session -> session.getAccuracyPercent())
                .collect(java.util.stream.Collectors.toList());
        
        if (!listeningAccuracies.isEmpty()) {
            totalAccuracy += listeningAccuracies.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            count++;
        }
        
        // Speaking accuracy
        List<Double> speakingAccuracies = speakingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .filter(session -> session.getPronunciationScore() != null)
                .map(session -> session.getPronunciationScore())
                .collect(java.util.stream.Collectors.toList());
        
        if (!speakingAccuracies.isEmpty()) {
            totalAccuracy += speakingAccuracies.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            count++;
        }
        
        // Practicing accuracy
        List<Double> practicingAccuracies = practicingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .filter(session -> session.getAccuracy() != null)
                .map(session -> session.getAccuracy())
                .collect(java.util.stream.Collectors.toList());
        
        if (!practicingAccuracies.isEmpty()) {
            totalAccuracy += practicingAccuracies.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            count++;
        }
        
        return count > 0 ? totalAccuracy / count : 0.0;
    }
    
    /**
     * Tạo skill progress map
     */
    private Map<String, SkillGoalProgress> createSkillProgress(Map<String, Integer> skillMinutes) {
        Map<String, SkillGoalProgress> skillProgress = new HashMap<>();
        
        // Mục tiêu mỗi skill (có thể customize sau)
        int targetPerSkill = 12; // 12 phút mỗi skill
        
        for (Map.Entry<String, Integer> entry : skillMinutes.entrySet()) {
            String skill = entry.getKey();
            Integer minutes = entry.getValue();
            
            double completionRate = Math.min(100.0, (double) minutes / targetPerSkill * 100);
            boolean isCompleted = minutes >= targetPerSkill;
            
            SkillGoalProgress progress = SkillGoalProgress.builder()
                    .skillName(skill)
                    .targetMinutes(targetPerSkill)
                    .completedMinutes(minutes)
                    .completionRate(completionRate)
                    .isCompleted(isCompleted)
                    .build();
                    
            skillProgress.put(skill, progress);
        }
        
        return skillProgress;
    }
    
    /**
     * Tạo motivational message
     */
    private String generateMotivationalMessage(double overallCompletion, boolean goalAchieved) {
        if (goalAchieved) {
            return "Tuyệt vời! Bạn đã hoàn thành tất cả mục tiêu hôm nay! ";
        } else if (overallCompletion >= 75) {
            return "Gần đạt mục tiêu rồi! Cố gắng thêm một chút nữa! ";
        } else if (overallCompletion >= 50) {
            return "Bạn đang trên đường hoàn thành mục tiêu! Tiếp tục nỗ lực! ";
        } else if (overallCompletion >= 25) {
            return "Hôm nay mới bắt đầu, hãy dành thêm thời gian học tập! ";
        } else {
            return "Đã đến lúc bắt đầu học rồi! Mỗi phút đều có giá trị! ";
        }
    }
    
    /**
     * Tạo next recommendation
     */
    private String generateNextRecommendation(Map<String, Integer> skillMinutes, double overallCompletion) {
        // Tìm skill có ít thời gian học nhất
        String leastStudiedSkill = skillMinutes.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("practicing");
        
        if (overallCompletion < 50) {
            return "Thử bắt đầu với " + leastStudiedSkill + " - skill này cần được cải thiện!";
        } else {
            return "Hãy duy trì momentum với " + leastStudiedSkill + " để cân bằng tất cả skills!";
        }
    }
    
    /**
     * Tính current streak (ngày học liên tục)
     */
    private int calculateCurrentStreak(String userId) {
        // Đây là logic đơn giản, có thể cải thiện bằng cách lưu streak vào database
        int streak = 0;
        LocalDate currentDate = LocalDate.now();
        
        for (int i = 0; i < 365; i++) { // Kiểm tra tối đa 365 ngày
            LocalDateTime startOfDay = currentDate.minusDays(i).atStartOfDay();
            LocalDateTime endOfDay = currentDate.minusDays(i).atTime(23, 59, 59);
            
            int dailySessions = calculateTotalSessions(userId, startOfDay, endOfDay);
            
            if (dailySessions > 0) {
                streak++;
            } else {
                break; // Ngắt streak nếu có ngày không học
            }
        }
        
        return streak;
    }
    
    /**
     * Tính longest streak từ trước đến nay
     */
    private int calculateLongestStreak(String userId) {
        // Logic tương tự current streak nhưng tìm streak dài nhất
        // Đây là implementation đơn giản, nên optimize cho production
        return calculateCurrentStreak(userId); // Placeholder
    }
    
    /**
     * Tạo streak message
     */
    private String generateStreakMessage(int currentStreak) {
        if (currentStreak == 0) {
            return "Hãy bắt đầu streak học tập của bạn hôm nay!";
        } else if (currentStreak == 1) {
            return "Streak đầu tiên! Hãy duy trì ngày mai!";
        } else if (currentStreak < 7) {
            return "Streak " + currentStreak + " ngày! Đang trên đường tạo thói quen!";
        } else if (currentStreak < 30) {
            return "Tuyệt vời! " + currentStreak + " ngày liên tục! Thói quen đã hình thành!";
        } else {
            return "Không thể tin được! " + currentStreak + " ngày liên tục! Bạn là champion! 🏆";
        }
    }
    
    /**
     * DTO cho thông tin streak
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class StreakInfoDTO {
        private String userId;
        private Integer currentStreak; // số ngày học liên tục hiện tại
        private Integer longestStreak; // streak dài nhất từng đạt được
        private String streakMessage; // message khuyến khích
    }
}