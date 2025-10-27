package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.dto.response.DailyGoalResponse;
import com.fit.progresstrackingservice.dto.response.SkillGoalProgress;
import com.fit.progresstrackingservice.dto.response.StreakInfoDTO;
import com.fit.progresstrackingservice.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller để quản lý Daily Goals và Progress Tracking tổng quan
 * Cung cấp endpoints để theo dõi mục tiêu hàng ngày và tiến độ tổng thể
 */
@RestController
@RequestMapping("/progress-tracking-service/api/daily-goal")
@RequiredArgsConstructor
@Slf4j
public class DailyGoalController {
    
    private final ListeningToeicSessionService listeningSessionService;
    private final SpeakingToeicSessionService speakingSessionService;
    private final WritingSessionService writingSessionService;
    private final ReadingToeicSessionService readingSessionService;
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
            log.info("Bắt đầu tính streak cho user: {}", userId);
            
            // Tính current streak và longest streak
            int currentStreak = calculateCurrentStreak(userId);
            int longestStreak = calculateLongestStreak(userId);
            
            // Lấy chi tiết các ngày học trong streak hiện tại
            List<LocalDate> streakDates = getStreakDates(userId, currentStreak);
            
            // Tính tổng thời gian học trong streak
            int totalStudyMinutes = calculateTotalStreakMinutes(userId, streakDates);
            
            // Tính thời gian bắt đầu và kết thúc streak
            LocalDate streakStartDate = streakDates.isEmpty() ? null : streakDates.get(streakDates.size() - 1);
            LocalDate streakEndDate = streakDates.isEmpty() ? null : streakDates.get(0);
            
            // Đảm bảo longest streak không nhỏ hơn current streak
            if (longestStreak < currentStreak) {
                longestStreak = currentStreak;
            }
            
            log.info("Kết quả streak user {}: current={}, longest={}, dates={}, totalMinutes={}", 
                    userId, currentStreak, longestStreak, streakDates.size(), totalStudyMinutes);
            
            StreakInfoDTO streakInfo = StreakInfoDTO.builder()
                    .userId(userId)
                    .currentStreak(currentStreak)
                    .longestStreak(longestStreak)
                    .streakMessage(generateStreakMessage(currentStreak))
                    .streakDates(streakDates)
                    .totalStudyMinutes(totalStudyMinutes)
                    .streakStartDate(streakStartDate)
                    .streakEndDate(streakEndDate)
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success(streakInfo, 
                    "Lấy thông tin streak thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy streak cho user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thông tin streak: " + e.getMessage()));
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
                .filter(session -> session.getTimeSpentSeconds() != null)
                .mapToLong(session -> session.getTimeSpentSeconds())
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
                .filter(session -> session.getCompletionPercentage() !=0)
                .map(session -> session.getCompletionPercentage().doubleValue())
                .collect(Collectors.toList());
        
        if (!listeningAccuracies.isEmpty()) {
            totalAccuracy += listeningAccuracies.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            count++;
        }
        
        // Speaking accuracy
        List<Double> speakingAccuracies = speakingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .filter(session -> session.getResultDiagues().getPronunciationScore() != 0.0)
                .map(session -> session.getResultDiagues().getPronunciationScore())
                .collect(Collectors.toList());
        
        if (!speakingAccuracies.isEmpty()) {
            totalAccuracy += speakingAccuracies.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            count++;
        }
        
        // Practicing accuracy
        List<Double> practicingAccuracies = practicingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay)
                .stream()
                .filter(session -> session.getAccuracy() != null)
                .map(session -> session.getAccuracy())
                .collect(Collectors.toList());
        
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
        int streak = 0;
        LocalDate currentDate = LocalDate.now();
        
        // Kiểm tra ngày hôm nay trước
        LocalDateTime todayStart = currentDate.atStartOfDay();
        LocalDateTime todayEnd = currentDate.atTime(23, 59, 59);
        int todaySessions = calculateTotalSessions(userId, todayStart, todayEnd);
        
        // Nếu hôm nay chưa học, bắt đầu từ ngày hôm qua
        int startDay = (todaySessions > 0) ? 0 : 1;
        
        for (int i = startDay; i < 365; i++) { // Kiểm tra tối đa 365 ngày
            LocalDate checkDate = currentDate.minusDays(i);
            LocalDateTime startOfDay = checkDate.atStartOfDay();
            LocalDateTime endOfDay = checkDate.atTime(23, 59, 59);
            
            int dailySessions = calculateTotalSessions(userId, startOfDay, endOfDay);
            
            if (dailySessions > 0) {
                streak++;
                log.debug("User {} học ngày {}: {} sessions", userId, checkDate, dailySessions);
            } else {
                log.debug("User {} không học ngày {}, kết thúc streak", userId, checkDate);
                break; // Ngắt streak nếu có ngày không học
            }
        }
        
        log.info("Current streak của user {}: {} ngày", userId, streak);
        return streak;
    }
    
    /**
     * Tính longest streak từ trước đến nay
     */
    private int calculateLongestStreak(String userId) {
        int longestStreak = 0;
        int currentStreakCount = 0;
        LocalDate currentDate = LocalDate.now();
        
        // Quét từ 365 ngày trước đến hôm nay để tìm streak dài nhất
        for (int i = 365; i >= 0; i--) {
            LocalDate checkDate = currentDate.minusDays(i);
            LocalDateTime startOfDay = checkDate.atStartOfDay();
            LocalDateTime endOfDay = checkDate.atTime(23, 59, 59);
            
            int dailySessions = calculateTotalSessions(userId, startOfDay, endOfDay);
            
            if (dailySessions > 0) {
                currentStreakCount++;
                // Cập nhật longest streak nếu cần
                if (currentStreakCount > longestStreak) {
                    longestStreak = currentStreakCount;
                }
            } else {
                currentStreakCount = 0; // Reset streak nếu không học
            }
        }
        
        log.info("Longest streak của user {}: {} ngày", userId, longestStreak);
        return longestStreak;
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
     * Lấy danh sách các ngày học trong streak hiện tại
     */
    private List<LocalDate> getStreakDates(String userId, int currentStreak) {
        List<LocalDate> streakDates = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();
        
        // Kiểm tra ngày hôm nay trước
        LocalDateTime todayStart = currentDate.atStartOfDay();
        LocalDateTime todayEnd = currentDate.atTime(23, 59, 59);
        int todaySessions = calculateTotalSessions(userId, todayStart, todayEnd);
        
        // Nếu hôm nay chưa học, bắt đầu từ ngày hôm qua
        int startDay = (todaySessions > 0) ? 0 : 1;
        
        for (int i = startDay; i < currentStreak + startDay; i++) {
            LocalDate checkDate = currentDate.minusDays(i);
            LocalDateTime startOfDay = checkDate.atStartOfDay();
            LocalDateTime endOfDay = checkDate.atTime(23, 59, 59);
            
            int dailySessions = calculateTotalSessions(userId, startOfDay, endOfDay);
            
            if (dailySessions > 0) {
                streakDates.add(checkDate);
                log.debug("Thêm ngày {} vào streak dates với {} sessions", checkDate, dailySessions);
            }
        }
        
        // Sắp xếp theo thứ tự từ gần nhất đến xa nhất
        streakDates.sort((date1, date2) -> date2.compareTo(date1));
        
        log.info("Streak dates của user {}: {}", userId, streakDates);
        return streakDates;
    }
    
    /**
     * Tính tổng thời gian học trong các ngày streak (phút)
     */
    private int calculateTotalStreakMinutes(String userId, List<LocalDate> streakDates) {
        int totalMinutes = 0;
        
        for (LocalDate date : streakDates) {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(23, 59, 59);
            
            Map<String, Integer> dailySkillMinutes = calculateSkillMinutes(userId, startOfDay, endOfDay);
            int dailyTotal = dailySkillMinutes.values().stream()
                    .mapToInt(Integer::intValue)
                    .sum();
            
            totalMinutes += dailyTotal;
        }
        
        return totalMinutes;
    }
    

}