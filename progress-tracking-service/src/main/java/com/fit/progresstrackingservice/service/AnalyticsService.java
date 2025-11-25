package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.dto.response.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service để phân tích và tạo báo cáo thống kê tổng quan
 * Chức năng chính: tính toán insights, trends và recommendations cho user
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {
    
    private final ListeningToeicSessionService listeningSessionService;
    private final SpeakingToeicSessionService speakingSessionService;
    private final WritingSessionService writingSessionService;
    private final ReadingToeicSessionService readingSessionService;
    private final PracticingSessionService practicingSessionService;
    
    /**
     * Tạo báo cáo thống kê tổng quan cho user
     * Tổng hợp tất cả skills để đưa ra cái nhìn toàn diện
     */
    public OverallStatsResponse generateOverallStats(String userId) {
        try {
            log.info("Đang tạo báo cáo thống kê tổng quan cho user: {}", userId);
            
            // Tính tổng thời gian học tất cả skills
            Long totalStudyTime = calculateTotalStudyTime(userId);
            
            // Tính tổng số sessions hoàn thành
            Long totalSessions = calculateTotalSessions(userId);
            
            // Tính accuracy trung bình tổng thể
            Double overallAccuracy = calculateOverallAccuracy(userId);
            
            // Tính xu hướng cải thiện (30 ngày gần nhất)
            Double improvementTrend = calculateOverallImprovementTrend(userId, 30);
            
            // Tính streak
            Integer currentStreak = calculateCurrentStreak(userId);
            Integer longestStreak = calculateLongestStreak(userId);
            
            // Tạo thống kê từng skill
            SkillStats listeningStats = generateListeningStats(userId);
            SkillStats speakingStats = generateSpeakingStats(userId);
            SkillStats writingStats = generateWritingStats(userId);
            SkillStats readingStats = generateReadingStats(userId);
            SkillStats practicingStats = generatePracticingStats(userId);
            
            return OverallStatsResponse.builder()
                    .totalStudyTimeSeconds(totalStudyTime)
                    .totalSessionsCompleted(totalSessions)
                    .overallAccuracy(overallAccuracy)
                    .listeningStats(listeningStats)
                    .speakingStats(speakingStats)
                    .writingStats(writingStats)
                    .readingStats(readingStats)
                    .practicingStats(practicingStats)
                    .improvementTrend(improvementTrend)
                    .currentStreak(currentStreak)
                    .longestStreak(longestStreak)
                    .build();
                    
        } catch (Exception e) {
            log.error("Lỗi khi tạo overall stats cho user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể tạo báo cáo thống kê", e);
        }
    }
    
    /**
     * Tạo báo cáo tiến độ theo thời gian
     */
    public ProgressReportResponse generateProgressReport(String userId, LocalDate startDate,
                                                        LocalDate endDate, String period) {
        try {
            log.info("Đang tạo báo cáo tiến độ cho user {} từ {} đến {}", userId, startDate, endDate);
            
            // Tạo summary báo cáo
            ReportSummary summary = generateReportSummary(userId, startDate, endDate);
            
            // Tạo daily progress data
            List<DailyProgress> dailyProgress = generateDailyProgress(userId, startDate, endDate);
            
            // Tạo phân tích và đề xuất
            String analysisText = generateAnalysisText(userId, startDate, endDate, summary);
            List<String> recommendations = generateRecommendations(userId, summary);
            List<String> achievements = generateAchievements(userId, summary);
            
            return ProgressReportResponse.builder()
                    .reportStartDate(startDate)
                    .reportEndDate(endDate)
                    .reportPeriod(period)
                    .summary(summary)
                    .dailyProgress(dailyProgress)
                    .analysisText(analysisText)
                    .recommendations(recommendations)
                    .achievements(achievements)
                    .build();
                    
        } catch (Exception e) {
            log.error("Lỗi khi tạo progress report cho user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể tạo báo cáo tiến độ", e);
        }
    }
    
    /**
     * Tính tổng thời gian học tất cả skills (giây)
     */
    private Long calculateTotalStudyTime(String userId) {
        Long listeningTime = listeningSessionService.calculateTotalStudyTime(userId);
        Long speakingTime = speakingSessionService.calculateTotalSpeakingTime(userId);
        Long writingTime = writingSessionService.calculateTotalWritingTime(userId);
        Long readingTime = readingSessionService.calculateTotalReadingTime(userId);
        Long practicingTime = practicingSessionService.calculateTotalPracticeTime(userId);
        
        return listeningTime + speakingTime + writingTime + readingTime + practicingTime;
    }
    
    /**
     * Tính tổng số sessions hoàn thành
     */
    private Long calculateTotalSessions(String userId) {
        Long listeningSessions = listeningSessionService.countCompletedTests(userId);
        Long speakingSessions = speakingSessionService.countCompletedDialogues(userId);
        Long writingSessions = writingSessionService.countCompletedWritings(userId);
        Long readingSessions = readingSessionService.countCompletedReadings(userId);
        Long practicingSessions = practicingSessionService.countCompletedExercises(userId);
        
        return listeningSessions + speakingSessions + writingSessions + readingSessions + practicingSessions;
    }
    
    /**
     * Tính accuracy trung bình tổng thể
     */
    private Double calculateOverallAccuracy(String userId) {
        List<Double> accuracies = new ArrayList<>();
        
        Double listeningAcc = listeningSessionService.calculateAverageAccuracy(userId);
        if (listeningAcc > 0) accuracies.add(listeningAcc);
        
        Double speakingAcc = speakingSessionService.calculateAverageAccuracy(userId);
        if (speakingAcc > 0) accuracies.add(speakingAcc);
        
        Double practicingAcc = practicingSessionService.calculateOverallAccuracy(userId);
        if (practicingAcc > 0) accuracies.add(practicingAcc);
        
        return accuracies.isEmpty() ? 0.0 : 
               accuracies.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
    
    /**
     * Tính xu hướng cải thiện tổng thể
     */
    private Double calculateOverallImprovementTrend(String userId, int days) {
        List<Double> trends = new ArrayList<>();
        
        Double speakingTrend = speakingSessionService.calculateImprovementTrend(userId, days);
        if (speakingTrend != null) trends.add(speakingTrend);
        
        Double writingTrend = writingSessionService.calculateWritingImprovementTrend(userId, days);
        if (writingTrend != null) trends.add(writingTrend);
        
        Double readingTrend = readingSessionService.calculateReadingImprovementTrend(userId, days);
        if (readingTrend != null) trends.add(readingTrend);
        
        Double practicingTrend = practicingSessionService.calculateAccuracyTrend(userId, days);
        if (practicingTrend != null) trends.add(practicingTrend);
        
        return trends.isEmpty() ? 0.0 : 
               trends.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
    
    /**
     * Tạo thống kê cho Listening skill
     */
    private SkillStats generateListeningStats(String userId) {
        Long sessions = listeningSessionService.countCompletedTests(userId);
        Long timeSeconds = listeningSessionService.calculateTotalStudyTime(userId);
        Double avgScore = listeningSessionService.calculateAverageAccuracy(userId);
        Double highestScore = listeningSessionService.getHighestScore(userId);
        
        return SkillStats.builder()
                .sessionsCompleted(sessions)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(0.0) // Tính sau nếu cần
                .strongestArea("Nghe hiểu conversation")
                .weakestArea("Nghe hiểu academic content")
                .build();
    }
    
    /**
     * Tạo thống kê cho Speaking skill
     */
    private SkillStats generateSpeakingStats(String userId) {
        Long sessions = speakingSessionService.countCompletedDialogues(userId);
        Long timeSeconds = speakingSessionService.calculateTotalSpeakingTime(userId);
        Double avgScore = speakingSessionService.calculateAverageAccuracy(userId);
        Double highestScore = speakingSessionService.getHighestAccuracy(userId);
        Double improvementRate = speakingSessionService.calculateImprovementTrend(userId, 30);
        
        return SkillStats.builder()
                .sessionsCompleted(sessions)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(improvementRate != null ? improvementRate : 0.0)
                .strongestArea("Phát âm rõ ràng")
                .weakestArea("Fluency trong dialogue dài")
                .build();
    }
    
    /**
     * Tạo thống kê cho Writing skill
     */
    private SkillStats generateWritingStats(String userId) {
        Long sessions = writingSessionService.countCompletedWritings(userId);
        Long timeSeconds = writingSessionService.calculateTotalWritingTime(userId);
        Double avgScore = writingSessionService.calculateAverageOverallScore(userId);
        Double highestScore = writingSessionService.getHighestOverallScore(userId);
        Double improvementRate = writingSessionService.calculateWritingImprovementTrend(userId, 30);
        
        return SkillStats.builder()
                .sessionsCompleted(sessions)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(improvementRate != null ? improvementRate : 0.0)
                .strongestArea("Grammar structure")
                .weakestArea("Vocabulary diversity")
                .build();
    }
    
    /**
     * Tạo thống kê cho Reading skill
     */
    private SkillStats generateReadingStats(String userId) {
        Long sessions = readingSessionService.countCompletedReadings(userId);
        Long timeSeconds = readingSessionService.calculateTotalReadingTime(userId);
        Double avgScore = readingSessionService.calculateAverageComprehensionScore(userId);
        Double highestScore = readingSessionService.getHighestComprehensionScore(userId);
        Double improvementRate = readingSessionService.calculateReadingImprovementTrend(userId, 30);
        
        return SkillStats.builder()
                .sessionsCompleted(sessions)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(improvementRate != null ? improvementRate : 0.0)
                .strongestArea("Reading comprehension")
                .weakestArea("Reading speed")
                .build();
    }
    
    /**
     * Tạo thống kê cho Practicing skill
     */
    private SkillStats generatePracticingStats(String userId) {
        Long sessions = practicingSessionService.countCompletedExercises(userId);
        Long timeSeconds = practicingSessionService.calculateTotalPracticeTime(userId);
        Double avgScore = practicingSessionService.calculateOverallAccuracy(userId);
        Double highestScore = practicingSessionService.getHighestAccuracy(userId);
        Double improvementRate = practicingSessionService.calculateAccuracyTrend(userId, 30);
        
        // Phân tích điểm mạnh/yếu từ activity types
        Map<String, Double> accuracyByType = practicingSessionService.calculateAccuracyByActivityType(userId);
        String strongestArea = accuracyByType.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> "Luyện tập " + entry.getKey())
                .orElse("Chưa xác định");
        
        String weakestArea = accuracyByType.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(entry -> "Luyện tập " + entry.getKey())
                .orElse("Chưa xác định");
        
        return SkillStats.builder()
                .sessionsCompleted(sessions)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(improvementRate != null ? improvementRate : 0.0)
                .strongestArea(strongestArea)
                .weakestArea(weakestArea)
                .build();
    }
    
    /**
     * Tính current streak - chuỗi ngày học liên tục tính đến hôm nay
     * Streak bắt đầu từ hôm nay và đếm ngược cho đến khi gặp ngày không học
     */
    private Integer calculateCurrentStreak(String userId) {
        int streak = 0;
        LocalDate currentDate = LocalDate.now();
        
        // Kiểm tra từ hôm nay trở về trước
        for (int i = 0; i < 365; i++) {
            LocalDate checkDate = currentDate.minusDays(i);
            LocalDateTime startOfDay = checkDate.atStartOfDay();
            LocalDateTime endOfDay = checkDate.atTime(23, 59, 59);
            
            boolean hasActivity = hasStudyActivityOnDate(userId, startOfDay, endOfDay);
            
            if (hasActivity) {
                streak++;
            } else {
                // Nếu là ngày đầu tiên (hôm nay) mà không có activity, streak = 0
                // Nếu không phải ngày đầu, dừng đếm
                break;
            }
        }
        
        return streak;
    }
    
    /**
     * Tính longest streak - chuỗi ngày học liên tục dài nhất trong lịch sử
     * Quét toàn bộ lịch sử học tập để tìm streak dài nhất
     */
    private Integer calculateLongestStreak(String userId) {
        int longestStreak = 0;
        int currentStreakCount = 0;
        LocalDate currentDate = LocalDate.now();
        
        // Quét ngược từ hôm nay về 365 ngày trước (hoặc có thể mở rộng)
        for (int i = 0; i < 365; i++) {
            LocalDate checkDate = currentDate.minusDays(i);
            LocalDateTime startOfDay = checkDate.atStartOfDay();
            LocalDateTime endOfDay = checkDate.atTime(23, 59, 59);
            
            boolean hasActivity = hasStudyActivityOnDate(userId, startOfDay, endOfDay);
            
            if (hasActivity) {
                currentStreakCount++;
                // Cập nhật longest nếu current streak lớn hơn
                if (currentStreakCount > longestStreak) {
                    longestStreak = currentStreakCount;
                }
            } else {
                // Reset streak khi gặp ngày không học
                currentStreakCount = 0;
            }
        }
        
        return longestStreak;
    }
    
    /**
     * Kiểm tra user có hoạt động học tập trong ngày không
     */
    private boolean hasStudyActivityOnDate(String userId, LocalDateTime startOfDay, LocalDateTime endOfDay) {
        boolean hasListening = !listeningSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).isEmpty();
        boolean hasSpeaking = !speakingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).isEmpty();
        boolean hasWriting = !writingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).isEmpty();
        boolean hasReading = !readingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).isEmpty();
        boolean hasPracticing = !practicingSessionService.getSessionsByUserAndDateRange(userId, startOfDay, endOfDay).isEmpty();
        
        return hasListening || hasSpeaking || hasWriting || hasReading || hasPracticing;
    }
    
    /**
     * Tạo summary báo cáo
     */
    private ReportSummary generateReportSummary(String userId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        
        // Tính số ngày học trong kỳ báo cáo
        int totalStudyDays = 0;
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(23, 59, 59);
            
            if (hasStudyActivityOnDate(userId, dayStart, dayEnd)) {
                totalStudyDays++;
            }
        }
        
        // Tính các thống kê khác cho kỳ báo cáo
        Long totalTimeMinutes = calculateTotalStudyTimeInPeriod(userId, start, end) / 60;
        Long totalSessions = calculateTotalSessionsInPeriod(userId, start, end);
        Double avgAccuracy = calculateAverageAccuracyInPeriod(userId, start, end);
        
        return ReportSummary.builder()
                .totalStudyDays(totalStudyDays)
                .totalStudyTimeMinutes(totalTimeMinutes)
                .totalSessionsCompleted(totalSessions)
                .averageAccuracy(avgAccuracy)
                .improvementPercentage(5.2) // Placeholder
                .mostActiveSkill("practicing")
                .mostImprovedSkill("speaking")
                .build();
    }
    
    /**
     * Tạo daily progress data
     */
    private List<DailyProgress> generateDailyProgress(String userId, LocalDate startDate, LocalDate endDate) {
        List<DailyProgress> dailyProgress = new ArrayList<>();
        
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(23, 59, 59);
            
            // Tính thời gian học từng skill trong ngày
            Map<String, Integer> skillMinutes = calculateSkillMinutesInDay(userId, dayStart, dayEnd);
            
            DailyProgress progress = DailyProgress.builder()
                    .date(date)
                    .studyTimeMinutes(skillMinutes.values().stream().mapToInt(Integer::intValue).sum())
                    .sessionsCompleted(calculateTotalSessionsInPeriod(userId, dayStart, dayEnd).intValue())
                    .averageAccuracy(calculateAverageAccuracyInPeriod(userId, dayStart, dayEnd))
                    .listeningMinutes(skillMinutes.getOrDefault("listening", 0))
                    .speakingMinutes(skillMinutes.getOrDefault("speaking", 0))
                    .writingMinutes(skillMinutes.getOrDefault("writing", 0))
                    .readingMinutes(skillMinutes.getOrDefault("reading", 0))
                    .practicingMinutes(skillMinutes.getOrDefault("practicing", 0))
                    .dailyGoalAchieved(skillMinutes.values().stream().mapToInt(Integer::intValue).sum() >= 60)
                    .build();
                    
            dailyProgress.add(progress);
        }
        
        return dailyProgress;
    }
    
    /**
     * Tạo analysis text
     */
    private String generateAnalysisText(String userId, LocalDate startDate, LocalDate endDate,
                                      ReportSummary summary) {
        StringBuilder analysis = new StringBuilder();
        
        analysis.append("Trong kỳ báo cáo từ ").append(startDate).append(" đến ").append(endDate)
                .append(", bạn đã học ").append(summary.getTotalStudyDays()).append(" ngày ");
        
        if (summary.getTotalStudyDays() >= (endDate.toEpochDay() - startDate.toEpochDay() + 1) * 0.8) {
            analysis.append("- đây là một consistency tuyệt vời! ");
        } else if (summary.getTotalStudyDays() >= (endDate.toEpochDay() - startDate.toEpochDay() + 1) * 0.5) {
            analysis.append("- consistency khá tốt, hãy cố gắng học đều hơn! ");
        } else {
            analysis.append("- hãy cố gắng tạo thói quen học tập đều đặn hơn! ");
        }
        
        analysis.append("Tổng thời gian học là ").append(summary.getTotalStudyTimeMinutes())
                .append(" phút với ").append(summary.getTotalSessionsCompleted()).append(" sessions hoàn thành. ");
        
        analysis.append("Độ chính xác trung bình đạt ").append(String.format("%.1f", summary.getAverageAccuracy()))
                .append("%. ");
        
        if (summary.getAverageAccuracy() >= 85) {
            analysis.append("Kết quả rất xuất sắc!");
        } else if (summary.getAverageAccuracy() >= 75) {
            analysis.append("Kết quả tốt, tiếp tục duy trì!");
        } else {
            analysis.append("Còn nhiều tiềm năng để cải thiện!");
        }
        
        return analysis.toString();
    }
    
    /**
     * Tạo recommendations
     */
    private List<String> generateRecommendations(String userId, ReportSummary summary) {
        List<String> recommendations = new ArrayList<>();
        
        if (summary.getAverageAccuracy() < 75) {
            recommendations.add("Tập trung luyện tập những bài cơ bản để củng cố nền tảng");
        }
        
        if (summary.getTotalStudyDays() < 20) {
            recommendations.add("Tạo thói quen học đều đặn mỗi ngày, dù chỉ 15-20 phút");
        }
        
        recommendations.add("Cân bằng thời gian giữa các skills để phát triển toàn diện");
        recommendations.add("Đặt mục tiêu cụ thể cho tuần tới để duy trì động lực");
        
        return recommendations;
    }
    
    /**
     * Tạo achievements
     */
    private List<String> generateAchievements(String userId,ReportSummary summary) {
        List<String> achievements = new ArrayList<>();
        
        if (summary.getTotalStudyDays() >= 25) {
            achievements.add("🏆 Consistency Champion: Học trên 25 ngày!");
        }
        
        if (summary.getAverageAccuracy() >= 85) {
            achievements.add("🎯 Accuracy Master: Đạt độ chính xác trên 85%!");
        }
        
        if (summary.getTotalStudyTimeMinutes() >= 1800) {
            achievements.add("⏰ Time Warrior: Học trên 30 giờ trong kỳ!");
        }
        
        if (achievements.isEmpty()) {
            achievements.add("🌟 Progress Maker: Tiếp tục cải thiện mỗi ngày!");
        }
        
        return achievements;
    }
    
    // Helper methods cho calculations
    private Long calculateTotalStudyTimeInPeriod(String userId, LocalDateTime start, LocalDateTime end) {
        Long listeningTime = listeningSessionService.getSessionsByUserAndDateRange(userId, start, end)
                .stream().filter(s -> s.getTimeSpent() != null).mapToLong(s -> s.getTimeSpent()).sum();
        
        Long writingTime = writingSessionService.getSessionsByUserAndDateRange(userId, start, end)
                .stream().filter(s -> s.getTimeSpentSeconds() != null).mapToLong(s -> s.getTimeSpentSeconds()).sum();
        
        Long readingTime = readingSessionService.getSessionsByUserAndDateRange(userId, start, end)
                .stream().filter(s -> s.getTimeSpentSeconds() != null).mapToLong(s -> s.getTimeSpentSeconds()).sum();
        
        Long practicingTime = practicingSessionService.getSessionsByUserAndDateRange(userId, start, end)
                .stream().filter(s -> s.getTimeSpentSeconds() != null).mapToLong(s -> s.getTimeSpentSeconds()).sum();
        
        return listeningTime + writingTime + readingTime + practicingTime;
    }
    
    private Long calculateTotalSessionsInPeriod(String userId, LocalDateTime start, LocalDateTime end) {
        return (long) (listeningSessionService.getSessionsByUserAndDateRange(userId, start, end).size() +
                speakingSessionService.getSessionsByUserAndDateRange(userId, start, end).size() +
                writingSessionService.getSessionsByUserAndDateRange(userId, start, end).size() +
                readingSessionService.getSessionsByUserAndDateRange(userId, start, end).size() +
                practicingSessionService.getSessionsByUserAndDateRange(userId, start, end).size());
    }
    
    private Double calculateAverageAccuracyInPeriod(String userId, LocalDateTime start, LocalDateTime end) {
        List<Double> accuracies = new ArrayList<>();
        
        listeningSessionService.getSessionsByUserAndDateRange(userId, start, end)
                .stream().filter(s -> s.getCompletionPercentage() != null)
                .forEach(s -> accuracies.add(Double.valueOf(s.getCompletionPercentage())));
        
        speakingSessionService.getSessionsByUserAndDateRange(userId, start, end)
                .stream().filter(s -> s.getResultDiagues().getPronunciationScore() != 0.0)
                .forEach(s -> accuracies.add(s.getResultDiagues().getPronunciationScore()));
        
        practicingSessionService.getSessionsByUserAndDateRange(userId, start, end)
                .stream().filter(s -> s.getAccuracy() != null)
                .forEach(s -> accuracies.add(s.getAccuracy()));
        
        return accuracies.isEmpty() ? 0.0 : accuracies.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
    
    private Map<String, Integer> calculateSkillMinutesInDay(String userId, LocalDateTime dayStart, LocalDateTime dayEnd) {
        Map<String, Integer> skillMinutes = new HashMap<>();
        
        long listeningSeconds = listeningSessionService.getSessionsByUserAndDateRange(userId, dayStart, dayEnd)
                .stream().filter(s -> s.getTimeSpent() != null).mapToLong(s -> s.getTimeSpent()).sum();
        skillMinutes.put("listening", (int) (listeningSeconds / 60));
        
        long writingSeconds = writingSessionService.getSessionsByUserAndDateRange(userId, dayStart, dayEnd)
                .stream().filter(s -> s.getTimeSpentSeconds() != null).mapToLong(s -> s.getTimeSpentSeconds()).sum();
        skillMinutes.put("writing", (int) (writingSeconds / 60));
        
        long readingSeconds = readingSessionService.getSessionsByUserAndDateRange(userId, dayStart, dayEnd)
                .stream().filter(s -> s.getTimeSpentSeconds() != null).mapToLong(s -> s.getTimeSpentSeconds()).sum();
        skillMinutes.put("reading", (int) (readingSeconds / 60));
        
        long practicingSeconds = practicingSessionService.getSessionsByUserAndDateRange(userId, dayStart, dayEnd)
                .stream().filter(s -> s.getTimeSpentSeconds() != null).mapToLong(s -> s.getTimeSpentSeconds()).sum();
        skillMinutes.put("practicing", (int) (practicingSeconds / 60));
        
        // Speaking time calculation (based on duration)
        long speakingSeconds = speakingSessionService.getSessionsByUserAndDateRange(userId, dayStart, dayEnd)
                .stream().mapToLong(session -> {
                    if (session.getStartTime() != null && session.getCompletedAt() != null) {
                        return java.time.Duration.between(session.getStartTime(), session.getCompletedAt()).getSeconds();
                    }
                    return 0L;
                }).sum();
        skillMinutes.put("speaking", (int) (speakingSeconds / 60));
        
        return skillMinutes;
    }
}