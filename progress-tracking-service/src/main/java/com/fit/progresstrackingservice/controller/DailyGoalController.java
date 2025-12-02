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
     * OPTIMIZED: Lấy streak học tập của user
     * GET /progress-tracking/api/daily-goal/user/{userId}/streak
     */
    @GetMapping("/user/{userId}/streak")
    public ResponseEntity<ApiResponse<StreakInfoDTO>> getStudyStreak(
            @PathVariable String userId) {
        
        try {
            log.info("Bắt đầu tính streak cho user: {}", userId);
            
            // OPTIMIZATION: Fetch tất cả sessions 1 lần duy nhất
            LocalDateTime farPast = LocalDateTime.of(2020, 1, 1, 0, 0);
            LocalDateTime now = LocalDateTime.now();
            
            var listeningSessions = listeningSessionService.getSessionsByUserAndDateRange(userId, farPast, now);
            var speakingSessions = speakingSessionService.getSessionsByUserAndDateRange(userId, farPast, now);
            var writingSessions = writingSessionService.getSessionsByUserAndDateRange(userId, farPast, now);
            var readingSessions = readingSessionService.getSessionsByUserAndDateRange(userId, farPast, now);
            var practicingSessions = practicingSessionService.getSessionsByUserAndDateRange(userId, farPast, now);
            
            log.debug("Đã fetch sessions: listening={}, speaking={}, writing={}, reading={}, practicing={}", 
                    listeningSessions.size(), speakingSessions.size(), writingSessions.size(),
                    readingSessions.size(), practicingSessions.size());
            
            // Tạo Set các ngày có activity từ sessions
            java.util.Set<LocalDate> activityDates = new java.util.TreeSet<>();
            listeningSessions.forEach(s -> { if (s.getStartTime() != null) activityDates.add(s.getStartTime().toLocalDate()); });
            speakingSessions.forEach(s -> { if (s.getStartTime() != null) activityDates.add(s.getStartTime().toLocalDate()); });
            writingSessions.forEach(s -> { if (s.getStartTime() != null) activityDates.add(s.getStartTime().toLocalDate()); });
            readingSessions.forEach(s -> { if (s.getStartTime() != null) activityDates.add(s.getStartTime().toLocalDate()); });
            practicingSessions.forEach(s -> { if (s.getStartTime() != null) activityDates.add(s.getStartTime().toLocalDate()); });
            
            log.debug("Tổng số ngày có activity: {}", activityDates.size());
            
            // Tính current streak và longest streak từ activityDates
            int currentStreak = calculateCurrentStreakOptimized(activityDates);
            int longestStreak = calculateLongestStreakOptimized(activityDates);
            
            // Đảm bảo longest streak không nhỏ hơn current streak
            if (longestStreak < currentStreak) {
                longestStreak = currentStreak;
            }
            
            // Lấy chi tiết các ngày học trong streak hiện tại
            List<LocalDate> streakDates = getStreakDatesOptimized(activityDates, currentStreak);
            
            // Tính tổng thời gian học trong streak từ sessions đã fetch
            int totalStudyMinutes = calculateTotalStreakMinutesOptimized(
                    streakDates, listeningSessions, speakingSessions, writingSessions, 
                    readingSessions, practicingSessions);
            
            // Tính thời gian bắt đầu và kết thúc streak
            LocalDate streakStartDate = streakDates.isEmpty() ? null : streakDates.get(streakDates.size() - 1);
            LocalDate streakEndDate = streakDates.isEmpty() ? null : streakDates.get(0);
            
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
     * OPTIMIZED: Tính current streak từ activityDates
     */
    private int calculateCurrentStreakOptimized(java.util.Set<LocalDate> activityDates) {
        if (activityDates.isEmpty()) {
            return 0;
        }
        
        LocalDate today = LocalDate.now();
        int streak = 0;
        LocalDate checkDate = today;
        
        // Kiểm tra liên tục đến khi gặp ngày không có activity
        while (activityDates.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }
        
        log.info("Current streak: {} ngày", streak);
        return streak;
    }
    
    /**
     * OPTIMIZED: Tính longest streak từ activityDates
     */
    private int calculateLongestStreakOptimized(java.util.Set<LocalDate> activityDates) {
        if (activityDates.isEmpty()) {
            return 0;
        }
        
        int longestStreak = 1;
        int currentStreakCount = 1;
        LocalDate prevDate = null;
        
        for (LocalDate date : activityDates) {
            if (prevDate != null) {
                if (date.equals(prevDate.plusDays(1))) {
                    currentStreakCount++;
                    longestStreak = Math.max(longestStreak, currentStreakCount);
                } else {
                    currentStreakCount = 1;
                }
            }
            prevDate = date;
        }
        
        log.info("Longest streak: {} ngày", longestStreak);
        return longestStreak;
    }
    
    /**
     * OPTIMIZED: Lấy streak dates từ activityDates
     */
    private List<LocalDate> getStreakDatesOptimized(java.util.Set<LocalDate> activityDates, int currentStreak) {
        List<LocalDate> streakDates = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate checkDate = today;
        
        for (int i = 0; i < currentStreak; i++) {
            if (activityDates.contains(checkDate)) {
                streakDates.add(checkDate);
            }
            checkDate = checkDate.minusDays(1);
        }
        
        // Sắp xếp theo thứ tự từ gần nhất đến xa nhất
        streakDates.sort((date1, date2) -> date2.compareTo(date1));
        
        log.info("Streak dates: {}", streakDates);
        return streakDates;
    }
    
    /**
     * OPTIMIZED: Tính tổng thời gian học trong streak từ sessions đã fetch
     */
    private int calculateTotalStreakMinutesOptimized(List<LocalDate> streakDates,
                                                     List<?> listeningSessions, List<?> speakingSessions,
                                                     List<?> writingSessions, List<?> readingSessions,
                                                     List<?> practicingSessions) {
        int totalMinutes = 0;
        
        for (LocalDate date : streakDates) {
            // Listening time
            long listeningSeconds = listeningSessions.stream()
                    .filter(s -> {
                        var session = (com.fit.progresstrackingservice.entity.ListeningToeicSession)s;
                        return session.getStartTime() != null && 
                               session.getStartTime().toLocalDate().equals(date) &&
                               session.getTimeSpent() != null;
                    })
                    .mapToLong(s -> ((com.fit.progresstrackingservice.entity.ListeningToeicSession)s).getTimeSpent())
                    .sum();
            
            // Speaking time
            long speakingSeconds = speakingSessions.stream()
                    .filter(s -> {
                        var session = (com.fit.progresstrackingservice.entity.SpeakingToeicSession)s;
                        return session.getStartTime() != null && 
                               session.getStartTime().toLocalDate().equals(date) &&
                               session.getCompletedAt() != null;
                    })
                    .mapToLong(s -> {
                        var session = (com.fit.progresstrackingservice.entity.SpeakingToeicSession)s;
                        return java.time.Duration.between(session.getStartTime(), session.getCompletedAt()).getSeconds();
                    })
                    .sum();
            
            // Writing time
            long writingSeconds = writingSessions.stream()
                    .filter(s -> {
                        var session = (com.fit.progresstrackingservice.entity.WritingSession)s;
                        return session.getStartTime() != null && 
                               session.getStartTime().toLocalDate().equals(date) &&
                               session.getTimeSpentSeconds() != null;
                    })
                    .mapToLong(s -> ((com.fit.progresstrackingservice.entity.WritingSession)s).getTimeSpentSeconds())
                    .sum();
            
            // Reading time
            long readingSeconds = readingSessions.stream()
                    .filter(s -> {
                        var session = (com.fit.progresstrackingservice.entity.ReadingToeicSession)s;
                        return session.getStartTime() != null && 
                               session.getStartTime().toLocalDate().equals(date) &&
                               session.getTimeSpentSeconds() != null;
                    })
                    .mapToLong(s -> ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getTimeSpentSeconds())
                    .sum();
            
            // Practicing time
            long practicingSeconds = practicingSessions.stream()
                    .filter(s -> {
                        var session = (com.fit.progresstrackingservice.entity.PracticingSession)s;
                        return session.getStartTime() != null && 
                               session.getStartTime().toLocalDate().equals(date) &&
                               session.getTimeSpentSeconds() != null;
                    })
                    .mapToLong(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getTimeSpentSeconds())
                    .sum();
            
            int dailyMinutes = (int)((listeningSeconds + speakingSeconds + writingSeconds + 
                                     readingSeconds + practicingSeconds) / 60);
            totalMinutes += dailyMinutes;
        }
        
        return totalMinutes;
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
}