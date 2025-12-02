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
     * OPTIMIZED: Fetch data once và tính toán trong memory
     */
    public OverallStatsResponse generateOverallStats(String userId) {
        try {
            log.info("Đang tạo báo cáo thống kê tổng quan cho user: {}", userId);
            
            // OPTIMIZATION: Fetch tất cả sessions 1 lần duy nhất
            var listeningSessions = listeningSessionService.getSessionsByUserId(userId);
            var speakingSessions = speakingSessionService.getSessionsByUserId(userId);
            var writingSessions = writingSessionService.getSessionsByUserId(userId);
            // ReadingToeicSessionService doesn't have getSessionsByUserId, get all sessions using date range
            LocalDateTime farPast = LocalDateTime.of(2020, 1, 1, 0, 0);
            LocalDateTime now = LocalDateTime.now();
            var readingSessions = readingSessionService.getSessionsByUserAndDateRange(userId, farPast, now);
            var practicingSessions = practicingSessionService.getSessionsByUserId(userId);
            
            // Tính toán metrics từ cached data
            Long totalStudyTime = calculateTotalStudyTimeFromSessions(
                listeningSessions, speakingSessions, writingSessions, readingSessions, practicingSessions);
            
            Long totalSessions = calculateTotalSessionsFromSessions(
                listeningSessions, speakingSessions, writingSessions, readingSessions, practicingSessions);
            
            Double overallAccuracy = calculateOverallAccuracyFromSessions(
                listeningSessions, speakingSessions, practicingSessions);
            
            // Tính xu hướng cải thiện (30 ngày gần nhất) - optimized
            Double improvementTrend = calculateOverallImprovementTrendFromSessions(
                speakingSessions, writingSessions, readingSessions, practicingSessions, 30);
            
            // OPTIMIZATION: Tính streak từ sessions đã có, không loop 365 ngày
            Integer currentStreak = calculateCurrentStreakOptimized(
                listeningSessions, speakingSessions, writingSessions, readingSessions, practicingSessions);
            Integer longestStreak = calculateLongestStreakOptimized(
                listeningSessions, speakingSessions, writingSessions, readingSessions, practicingSessions);
            
            // Tạo thống kê từng skill từ data đã fetch
            SkillStats listeningStats = generateListeningStatsFromSessions(listeningSessions);
            SkillStats speakingStats = generateSpeakingStatsFromSessions(speakingSessions);
            SkillStats writingStats = generateWritingStatsFromSessions(writingSessions);
            SkillStats readingStats = generateReadingStatsFromSessions(readingSessions);
            SkillStats practicingStats = generatePracticingStatsFromSessions(practicingSessions);
            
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
     * OPTIMIZED: Tạo báo cáo tiến độ theo thời gian
     */
    public ProgressReportResponse generateProgressReport(String userId, LocalDate startDate,
                                                        LocalDate endDate, String period) {
        try {
            log.info("Đang tạo báo cáo tiến độ cho user {} từ {} đến {}", userId, startDate, endDate);
            
            LocalDateTime start = startDate.atStartOfDay();
            LocalDateTime end = endDate.atTime(23, 59, 59);
            
            // OPTIMIZATION: Fetch tất cả sessions trong khoảng thời gian 1 lần
            var listeningSessions = listeningSessionService.getSessionsByUserAndDateRange(userId, start, end);
            var speakingSessions = speakingSessionService.getSessionsByUserAndDateRange(userId, start, end);
            var writingSessions = writingSessionService.getSessionsByUserAndDateRange(userId, start, end);
            var readingSessions = readingSessionService.getSessionsByUserAndDateRange(userId, start, end);
            var practicingSessions = practicingSessionService.getSessionsByUserAndDateRange(userId, start, end);
            
            // Tạo summary báo cáo từ sessions đã fetch
            ReportSummary summary = generateReportSummaryFromSessions(
                    startDate, endDate, listeningSessions, speakingSessions, writingSessions, 
                    readingSessions, practicingSessions);
            
            // Tạo daily progress data từ sessions đã fetch
            List<DailyProgress> dailyProgress = generateDailyProgressFromSessions(
                    startDate, endDate, listeningSessions, speakingSessions, writingSessions,
                    readingSessions, practicingSessions);
            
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
     * OPTIMIZED: Tính tổng thời gian học từ sessions đã fetch
     */
    private Long calculateTotalStudyTimeFromSessions(List<?> listeningSessions, List<?> speakingSessions,
                                                     List<?> writingSessions, List<?> readingSessions,
                                                     List<?> practicingSessions) {
        Long listeningTime = listeningSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.ListeningToeicSession)s).getTimeSpent() != null)
                .mapToLong(s -> ((com.fit.progresstrackingservice.entity.ListeningToeicSession)s).getTimeSpent())
                .sum();
        
        Long speakingTime = speakingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getStartTime() != null 
                          && ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getCompletedAt() != null)
                .mapToLong(s -> {
                    var session = (com.fit.progresstrackingservice.entity.SpeakingToeicSession)s;
                    return java.time.Duration.between(session.getStartTime(), session.getCompletedAt()).getSeconds();
                })
                .sum();
        
        Long writingTime = writingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.WritingSession)s).getTimeSpentSeconds() != null)
                .mapToLong(s -> ((com.fit.progresstrackingservice.entity.WritingSession)s).getTimeSpentSeconds())
                .sum();
        
        Long readingTime = readingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getTimeSpentSeconds() != null)
                .mapToLong(s -> ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getTimeSpentSeconds())
                .sum();
        
        Long practicingTime = practicingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getTimeSpentSeconds() != null)
                .mapToLong(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getTimeSpentSeconds())
                .sum();
        
        return listeningTime + speakingTime + writingTime + readingTime + practicingTime;
    }
    
    /**
     * OPTIMIZED: Tính tổng số sessions từ sessions đã fetch
     */
    private Long calculateTotalSessionsFromSessions(List<?> listeningSessions, List<?> speakingSessions,
                                                    List<?> writingSessions, List<?> readingSessions,
                                                    List<?> practicingSessions) {
        Long listening = listeningSessions.stream()
                .filter(s -> "COMPLETED".equals(((com.fit.progresstrackingservice.entity.ListeningToeicSession)s).getStatus()))
                .count();
        
        Long speaking = speakingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getCompletedAt() != null)
                .count();
        
        Long writing = writingSessions.stream()
                .filter(s -> Boolean.TRUE.equals(((com.fit.progresstrackingservice.entity.WritingSession)s).getIsCompleted()))
                .count();
        
        Long reading = readingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getEndTime() != null)
                .count();
        
        Long practicing = practicingSessions.stream()
                .filter(s -> Boolean.TRUE.equals(((com.fit.progresstrackingservice.entity.PracticingSession)s).getIsCompleted()))
                .count();
        
        return listening + speaking + writing + reading + practicing;
    }
    
    /**
     * OPTIMIZED: Tính accuracy từ sessions đã fetch
     */
    private Double calculateOverallAccuracyFromSessions(List<?> listeningSessions, List<?> speakingSessions,
                                                        List<?> practicingSessions) {
        List<Double> accuracies = new ArrayList<>();
        
        // Listening accuracy
        double listeningAcc = listeningSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.ListeningToeicSession)s).getCompletionPercentage() != null)
                .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.ListeningToeicSession)s).getCompletionPercentage())
                .average().orElse(0.0);
        if (listeningAcc > 0) accuracies.add(listeningAcc);
        
        // Speaking accuracy
        double speakingAcc = speakingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getResultDiagues() != null
                          && ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getResultDiagues().getPronunciationScore() != 0.0)
                .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getResultDiagues().getPronunciationScore())
                .average().orElse(0.0);
        if (speakingAcc > 0) accuracies.add(speakingAcc);
        
        // Practicing accuracy
        double practicingAcc = practicingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getAccuracy() != null)
                .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getAccuracy())
                .average().orElse(0.0);
        if (practicingAcc > 0) accuracies.add(practicingAcc);
        
        return accuracies.isEmpty() ? 0.0 : 
               accuracies.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
    
    /**
     * OPTIMIZED: Tính trend từ sessions đã fetch
     */
    private Double calculateOverallImprovementTrendFromSessions(List<?> speakingSessions, List<?> writingSessions,
                                                                List<?> readingSessions, List<?> practicingSessions,
                                                                int days) {
        List<Double> trends = new ArrayList<>();
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        
        // Speaking trend
        var recentSpeaking = speakingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getCompletedAt() != null
                          && ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getCompletedAt().isAfter(cutoffDate))
                .collect(Collectors.toList());
        if (recentSpeaking.size() >= 2) {
            int mid = recentSpeaking.size() / 2;
            double firstHalf = recentSpeaking.stream().limit(mid)
                    .filter(s -> ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getResultDiagues() != null)
                    .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getResultDiagues().getPronunciationScore())
                    .average().orElse(0.0);
            double secondHalf = recentSpeaking.stream().skip(mid)
                    .filter(s -> ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getResultDiagues() != null)
                    .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.SpeakingToeicSession)s).getResultDiagues().getPronunciationScore())
                    .average().orElse(0.0);
            trends.add(secondHalf - firstHalf);
        }
        
        // Writing trend
        var recentWriting = writingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.WritingSession)s).getCompletedAt() != null
                          && ((com.fit.progresstrackingservice.entity.WritingSession)s).getCompletedAt().isAfter(cutoffDate))
                .collect(Collectors.toList());
        if (recentWriting.size() >= 2) {
            int mid = recentWriting.size() / 2;
            double firstHalf = recentWriting.stream().limit(mid)
                    .filter(s -> ((com.fit.progresstrackingservice.entity.WritingSession)s).getTotalScore() != null)
                    .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.WritingSession)s).getTotalScore())
                    .average().orElse(0.0);
            double secondHalf = recentWriting.stream().skip(mid)
                    .filter(s -> ((com.fit.progresstrackingservice.entity.WritingSession)s).getTotalScore() != null)
                    .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.WritingSession)s).getTotalScore())
                    .average().orElse(0.0);
            trends.add(secondHalf - firstHalf);
        }
        
        // Reading trend
        var recentReading = readingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getEndTime() != null
                          && ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getEndTime().isAfter(cutoffDate))
                .collect(Collectors.toList());
        if (recentReading.size() >= 2) {
            int mid = recentReading.size() / 2;
            double firstHalf = recentReading.stream().limit(mid)
                    .filter(s -> ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getCompletionPercentage() != null)
                    .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getCompletionPercentage())
                    .average().orElse(0.0);
            double secondHalf = recentReading.stream().skip(mid)
                    .filter(s -> ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getCompletionPercentage() != null)
                    .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.ReadingToeicSession)s).getCompletionPercentage())
                    .average().orElse(0.0);
            trends.add(secondHalf - firstHalf);
        }
        
        // Practicing trend
        var recentPracticing = practicingSessions.stream()
                .filter(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getEndTime() != null
                          && ((com.fit.progresstrackingservice.entity.PracticingSession)s).getEndTime().isAfter(cutoffDate))
                .collect(Collectors.toList());
        if (recentPracticing.size() >= 2) {
            int mid = recentPracticing.size() / 2;
            double firstHalf = recentPracticing.stream().limit(mid)
                    .filter(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getAccuracy() != null)
                    .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getAccuracy())
                    .average().orElse(0.0);
            double secondHalf = recentPracticing.stream().skip(mid)
                    .filter(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getAccuracy() != null)
                    .mapToDouble(s -> ((com.fit.progresstrackingservice.entity.PracticingSession)s).getAccuracy())
                    .average().orElse(0.0);
            trends.add(secondHalf - firstHalf);
        }
        
        return trends.isEmpty() ? 0.0 : 
               trends.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
    
    /**
     * OPTIMIZED: Tạo thống kê cho Listening skill từ sessions đã fetch
     */
    private SkillStats generateListeningStatsFromSessions(List<?> sessions) {
        var listeningSessions = sessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.ListeningToeicSession)s)
                .collect(Collectors.toList());
        
        Long sessionsCount = listeningSessions.stream()
                .filter(s -> "COMPLETED".equals(s.getStatus()))
                .count();
        
        Long timeSeconds = listeningSessions.stream()
                .filter(s -> s.getTimeSpent() != null)
                .mapToLong(s -> s.getTimeSpent())
                .sum();
        
        Double avgScore = listeningSessions.stream()
                .filter(s -> s.getCompletionPercentage() != null)
                .mapToDouble(s -> s.getCompletionPercentage())
                .average().orElse(0.0);
        
        Double highestScore = listeningSessions.stream()
                .filter(s -> s.getScore() != null)
                .mapToDouble(s -> s.getScore())
                .max().orElse(0.0);
        
        return SkillStats.builder()
                .sessionsCompleted(sessionsCount)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(0.0)
                .strongestArea("Nghe hiểu conversation")
                .weakestArea("Nghe hiểu academic content")
                .build();
    }
    
    /**
     * OPTIMIZED: Tạo thống kê cho Speaking skill từ sessions đã fetch
     */
    private SkillStats generateSpeakingStatsFromSessions(List<?> sessions) {
        var speakingSessions = sessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.SpeakingToeicSession)s)
                .collect(Collectors.toList());
        
        Long sessionsCount = speakingSessions.stream()
                .filter(s -> s.getCompletedAt() != null)
                .count();
        
        Long timeSeconds = speakingSessions.stream()
                .filter(s -> s.getStartTime() != null && s.getCompletedAt() != null)
                .mapToLong(s -> java.time.Duration.between(s.getStartTime(), s.getCompletedAt()).getSeconds())
                .sum();
        
        Double avgScore = speakingSessions.stream()
                .filter(s -> s.getResultDiagues() != null && s.getResultDiagues().getPronunciationScore() != 0.0)
                .mapToDouble(s -> s.getResultDiagues().getPronunciationScore())
                .average().orElse(0.0);
        
        Double highestScore = speakingSessions.stream()
                .filter(s -> s.getResultDiagues() != null && s.getResultDiagues().getPronunciationScore() != 0.0)
                .mapToDouble(s -> s.getResultDiagues().getPronunciationScore())
                .max().orElse(0.0);
        
        // Calculate improvement from sessions
        Double improvementRate = 0.0;
        if (speakingSessions.size() >= 2) {
            int mid = speakingSessions.size() / 2;
            double firstHalf = speakingSessions.stream().limit(mid)
                    .filter(s -> s.getResultDiagues() != null)
                    .mapToDouble(s -> s.getResultDiagues().getPronunciationScore())
                    .average().orElse(0.0);
            double secondHalf = speakingSessions.stream().skip(mid)
                    .filter(s -> s.getResultDiagues() != null)
                    .mapToDouble(s -> s.getResultDiagues().getPronunciationScore())
                    .average().orElse(0.0);
            improvementRate = secondHalf - firstHalf;
        }
        
        return SkillStats.builder()
                .sessionsCompleted(sessionsCount)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(improvementRate)
                .strongestArea("Phát âm rõ ràng")
                .weakestArea("Fluency trong dialogue dài")
                .build();
    }
    
    /**
     * OPTIMIZED: Tạo thống kê cho Writing skill từ sessions đã fetch
     */
    private SkillStats generateWritingStatsFromSessions(List<?> sessions) {
        var writingSessions = sessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.WritingSession)s)
                .collect(Collectors.toList());
        
        Long sessionsCount = writingSessions.stream()
                .filter(s -> Boolean.TRUE.equals(s.getIsCompleted()))
                .count();
        
        Long timeSeconds = writingSessions.stream()
                .filter(s -> s.getTimeSpentSeconds() != null)
                .mapToLong(s -> s.getTimeSpentSeconds())
                .sum();
        
        Double avgScore = writingSessions.stream()
                .filter(s -> s.getTotalScore() != null)
                .mapToDouble(s -> s.getTotalScore())
                .average().orElse(0.0);
        
        Double highestScore = writingSessions.stream()
                .filter(s -> s.getTotalScore() != null)
                .mapToDouble(s -> s.getTotalScore())
                .max().orElse(0.0);
        
        // Calculate improvement
        Double improvementRate = 0.0;
        if (writingSessions.size() >= 2) {
            int mid = writingSessions.size() / 2;
            double firstHalf = writingSessions.stream().limit(mid)
                    .filter(s -> s.getTotalScore() != null)
                    .mapToDouble(s -> s.getTotalScore())
                    .average().orElse(0.0);
            double secondHalf = writingSessions.stream().skip(mid)
                    .filter(s -> s.getTotalScore() != null)
                    .mapToDouble(s -> s.getTotalScore())
                    .average().orElse(0.0);
            improvementRate = secondHalf - firstHalf;
        }
        
        return SkillStats.builder()
                .sessionsCompleted(sessionsCount)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(improvementRate)
                .strongestArea("Grammar structure")
                .weakestArea("Vocabulary diversity")
                .build();
    }
    
    /**
     * OPTIMIZED: Tạo thống kê cho Reading skill từ sessions đã fetch
     */
    private SkillStats generateReadingStatsFromSessions(List<?> sessions) {
        var readingSessions = sessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.ReadingToeicSession)s)
                .collect(Collectors.toList());
        
        Long sessionsCount = readingSessions.stream()
                .filter(s -> s.getEndTime() != null)
                .count();
        
        Long timeSeconds = readingSessions.stream()
                .filter(s -> s.getTimeSpentSeconds() != null)
                .mapToLong(s -> s.getTimeSpentSeconds())
                .sum();
        
        Double avgScore = readingSessions.stream()
                .filter(s -> s.getCompletionPercentage() != null)
                .mapToDouble(s -> s.getCompletionPercentage())
                .average().orElse(0.0);
        
        Double highestScore = readingSessions.stream()
                .filter(s -> s.getTotalQuestions() != null)
                .mapToDouble(s -> s.getTotalQuestions())
                .max().orElse(0.0);
        
        // Calculate improvement
        Double improvementRate = 0.0;
        if (readingSessions.size() >= 2) {
            int mid = readingSessions.size() / 2;
            double firstHalf = readingSessions.stream().limit(mid)
                    .filter(s -> s.getCompletionPercentage() != null)
                    .mapToDouble(s -> s.getCompletionPercentage())
                    .average().orElse(0.0);
            double secondHalf = readingSessions.stream().skip(mid)
                    .filter(s -> s.getCompletionPercentage() != null)
                    .mapToDouble(s -> s.getCompletionPercentage())
                    .average().orElse(0.0);
            improvementRate = secondHalf - firstHalf;
        }
        
        return SkillStats.builder()
                .sessionsCompleted(sessionsCount)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(improvementRate)
                .strongestArea("Reading comprehension")
                .weakestArea("Reading speed")
                .build();
    }
    
    /**
     * OPTIMIZED: Tạo thống kê cho Practicing skill từ sessions đã fetch
     */
    private SkillStats generatePracticingStatsFromSessions(List<?> sessions) {
        var practicingSessions = sessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.PracticingSession)s)
                .collect(Collectors.toList());
        
        Long sessionsCount = practicingSessions.stream()
                .filter(s -> Boolean.TRUE.equals(s.getIsCompleted()))
                .count();
        
        Long timeSeconds = practicingSessions.stream()
                .filter(s -> s.getTimeSpentSeconds() != null)
                .mapToLong(s -> s.getTimeSpentSeconds())
                .sum();
        
        Double avgScore = practicingSessions.stream()
                .filter(s -> s.getAccuracy() != null)
                .mapToDouble(s -> s.getAccuracy())
                .average().orElse(0.0);
        
        Double highestScore = practicingSessions.stream()
                .filter(s -> s.getAccuracy() != null)
                .mapToDouble(s -> s.getAccuracy())
                .max().orElse(0.0);
        
        // Calculate improvement
        Double improvementRate = 0.0;
        if (practicingSessions.size() >= 2) {
            int mid = practicingSessions.size() / 2;
            double firstHalf = practicingSessions.stream().limit(mid)
                    .filter(s -> s.getAccuracy() != null)
                    .mapToDouble(s -> s.getAccuracy())
                    .average().orElse(0.0);
            double secondHalf = practicingSessions.stream().skip(mid)
                    .filter(s -> s.getAccuracy() != null)
                    .mapToDouble(s -> s.getAccuracy())
                    .average().orElse(0.0);
            improvementRate = secondHalf - firstHalf;
        }
        
        // Phân tích điểm mạnh/yếu từ activity types
        Map<String, Double> accuracyByType = practicingSessions.stream()
                .filter(s -> s.getAccuracy() != null && s.getActivityType() != null)
                .collect(Collectors.groupingBy(
                        s -> s.getActivityType(),
                        Collectors.averagingDouble(s -> s.getAccuracy())
                ));
        
        String strongestArea = accuracyByType.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> "Luyện tập " + entry.getKey())
                .orElse("Chưa xác định");
        
        String weakestArea = accuracyByType.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(entry -> "Luyện tập " + entry.getKey())
                .orElse("Chưa xác định");
        
        return SkillStats.builder()
                .sessionsCompleted(sessionsCount)
                .totalTimeSeconds(timeSeconds)
                .averageScore(avgScore)
                .highestScore(highestScore)
                .improvementRate(improvementRate)
                .strongestArea(strongestArea)
                .weakestArea(weakestArea)
                .build();
    }
    
    /**
     * OPTIMIZED: Tính current streak từ sessions đã có
     * Thay vì loop 365 ngày, chỉ cần xem sessions và check consecutive days
     */
    private Integer calculateCurrentStreakOptimized(List<?> listeningSessions, List<?> speakingSessions,
                                                   List<?> writingSessions, List<?> readingSessions,
                                                   List<?> practicingSessions) {
        try {
            // Tập hợp tất cả ngày có activity
            Set<LocalDate> activityDates = new java.util.TreeSet<>();
            
            listeningSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.ListeningToeicSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            speakingSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.SpeakingToeicSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            writingSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.WritingSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            readingSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.ReadingToeicSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            practicingSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.PracticingSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            if (activityDates.isEmpty()) {
                return 0;
            }
            
            // Đếm streak từ hôm nay về trước
            LocalDate today = LocalDate.now();
            int streak = 0;
            LocalDate checkDate = today;
            
            // Kiểm tra liên tục đến khi gặp ngày không có activity
            while (activityDates.contains(checkDate)) {
                streak++;
                checkDate = checkDate.minusDays(1);
            }
            
            return streak;
        } catch (Exception e) {
            log.error("Lỗi khi tính current streak: {}", e.getMessage());
            return 0;
        }
    }
    
    /**
     * OPTIMIZED: Tính longest streak từ sessions đã có
     */
    private Integer calculateLongestStreakOptimized(List<?> listeningSessions, List<?> speakingSessions,
                                                   List<?> writingSessions, List<?> readingSessions,
                                                   List<?> practicingSessions) {
        try {
            // Tập hợp tất cả ngày có activity và sắp xếp
            Set<LocalDate> activityDates = new java.util.TreeSet<>();
            
            listeningSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.ListeningToeicSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            speakingSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.SpeakingToeicSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            writingSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.WritingSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            readingSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.ReadingToeicSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            practicingSessions.forEach(s -> {
                var session = (com.fit.progresstrackingservice.entity.PracticingSession)s;
                if (session.getStartTime() != null) {
                    activityDates.add(session.getStartTime().toLocalDate());
                }
            });
            
            if (activityDates.isEmpty()) {
                return 0;
            }
            
            // Tìm longest streak
            int longestStreak = 1;
            int currentStreak = 1;
            LocalDate prevDate = null;
            
            for (LocalDate date : activityDates) {
                if (prevDate != null) {
                    // Kiểm tra nếu ngày liên tiếp
                    if (date.equals(prevDate.plusDays(1))) {
                        currentStreak++;
                        longestStreak = Math.max(longestStreak, currentStreak);
                    } else {
                        currentStreak = 1;
                    }
                }
                prevDate = date;
            }
            
            return longestStreak;
        } catch (Exception e) {
            log.error("Lỗi khi tính longest streak: {}", e.getMessage());
            return 0;
        }
    }
    
    /**
     * OPTIMIZED: Tạo summary báo cáo từ sessions đã fetch
     */
    private ReportSummary generateReportSummaryFromSessions(LocalDate startDate, LocalDate endDate,
                                                           List<?> listeningSessions, List<?> speakingSessions,
                                                           List<?> writingSessions, List<?> readingSessions,
                                                           List<?> practicingSessions) {
        // Tạo set các ngày có activity
        Set<LocalDate> activityDates = new HashSet<>();
        
        listeningSessions.forEach(s -> {
            var session = (com.fit.progresstrackingservice.entity.ListeningToeicSession)s;
            if (session.getStartTime() != null) {
                activityDates.add(session.getStartTime().toLocalDate());
            }
        });
        
        speakingSessions.forEach(s -> {
            var session = (com.fit.progresstrackingservice.entity.SpeakingToeicSession)s;
            if (session.getStartTime() != null) {
                activityDates.add(session.getStartTime().toLocalDate());
            }
        });
        
        writingSessions.forEach(s -> {
            var session = (com.fit.progresstrackingservice.entity.WritingSession)s;
            if (session.getStartTime() != null) {
                activityDates.add(session.getStartTime().toLocalDate());
            }
        });
        
        readingSessions.forEach(s -> {
            var session = (com.fit.progresstrackingservice.entity.ReadingToeicSession)s;
            if (session.getStartTime() != null) {
                activityDates.add(session.getStartTime().toLocalDate());
            }
        });
        
        practicingSessions.forEach(s -> {
            var session = (com.fit.progresstrackingservice.entity.PracticingSession)s;
            if (session.getStartTime() != null) {
                activityDates.add(session.getStartTime().toLocalDate());
            }
        });
        
        int totalStudyDays = activityDates.size();
        
        // Tính các thống kê khác từ sessions
        Long totalTimeSeconds = calculateTotalStudyTimeFromSessions(
                listeningSessions, speakingSessions, writingSessions, readingSessions, practicingSessions);
        Long totalTimeMinutes = totalTimeSeconds / 60;
        
        Long totalSessions = calculateTotalSessionsFromSessions(
                listeningSessions, speakingSessions, writingSessions, readingSessions, practicingSessions);
        
        Double avgAccuracy = calculateOverallAccuracyFromSessions(
                listeningSessions, speakingSessions, practicingSessions);
        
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
     * OPTIMIZED: Tạo daily progress data từ sessions đã fetch
     */
    private List<DailyProgress> generateDailyProgressFromSessions(LocalDate startDate, LocalDate endDate,
                                                                  List<?> listeningSessions, List<?> speakingSessions,
                                                                  List<?> writingSessions, List<?> readingSessions,
                                                                  List<?> practicingSessions) {
        List<DailyProgress> dailyProgress = new ArrayList<>();
        
        // Convert to typed lists for easier handling
        var listeningList = listeningSessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.ListeningToeicSession)s)
                .collect(Collectors.toList());
        var speakingList = speakingSessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.SpeakingToeicSession)s)
                .collect(Collectors.toList());
        var writingList = writingSessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.WritingSession)s)
                .collect(Collectors.toList());
        var readingList = readingSessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.ReadingToeicSession)s)
                .collect(Collectors.toList());
        var practicingList = practicingSessions.stream()
                .map(s -> (com.fit.progresstrackingservice.entity.PracticingSession)s)
                .collect(Collectors.toList());
        
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            final LocalDate currentDate = date;
            
            // Filter sessions cho ngày hiện tại
            var dayListening = listeningList.stream()
                    .filter(s -> s.getStartTime() != null && s.getStartTime().toLocalDate().equals(currentDate))
                    .collect(Collectors.toList());
            
            var daySpeaking = speakingList.stream()
                    .filter(s -> s.getStartTime() != null && s.getStartTime().toLocalDate().equals(currentDate))
                    .collect(Collectors.toList());
            
            var dayWriting = writingList.stream()
                    .filter(s -> s.getStartTime() != null && s.getStartTime().toLocalDate().equals(currentDate))
                    .collect(Collectors.toList());
            
            var dayReading = readingList.stream()
                    .filter(s -> s.getStartTime() != null && s.getStartTime().toLocalDate().equals(currentDate))
                    .collect(Collectors.toList());
            
            var dayPracticing = practicingList.stream()
                    .filter(s -> s.getStartTime() != null && s.getStartTime().toLocalDate().equals(currentDate))
                    .collect(Collectors.toList());
            
            // Tính minutes cho mỗi skill
            int listeningMinutes = (int)(dayListening.stream()
                    .filter(s -> s.getTimeSpent() != null)
                    .mapToLong(s -> s.getTimeSpent()).sum() / 60);
            
            int speakingMinutes = (int)(daySpeaking.stream()
                    .filter(s -> s.getStartTime() != null && s.getCompletedAt() != null)
                    .mapToLong(s -> java.time.Duration.between(s.getStartTime(), s.getCompletedAt()).getSeconds())
                    .sum() / 60);
            
            int writingMinutes = (int)(dayWriting.stream()
                    .filter(s -> s.getTimeSpentSeconds() != null)
                    .mapToLong(s -> s.getTimeSpentSeconds()).sum() / 60);
            
            int readingMinutes = (int)(dayReading.stream()
                    .filter(s -> s.getTimeSpentSeconds() != null)
                    .mapToLong(s -> s.getTimeSpentSeconds()).sum() / 60);
            
            int practicingMinutes = (int)(dayPracticing.stream()
                    .filter(s -> s.getTimeSpentSeconds() != null)
                    .mapToLong(s -> s.getTimeSpentSeconds()).sum() / 60);
            
            int totalMinutes = listeningMinutes + speakingMinutes + writingMinutes + readingMinutes + practicingMinutes;
            
            // Tính sessions và accuracy cho ngày
            long sessionsCompleted = dayListening.stream().filter(s -> "COMPLETED".equals(s.getStatus())).count()
                    + daySpeaking.stream().filter(s -> s.getCompletedAt() != null).count()
                    + dayWriting.stream().filter(s -> Boolean.TRUE.equals(s.getIsCompleted())).count()
                    + dayReading.stream().filter(s -> s.getEndTime() != null).count()
                    + dayPracticing.stream().filter(s -> Boolean.TRUE.equals(s.getIsCompleted())).count();
            
            List<Double> accuracies = new ArrayList<>();
            dayListening.stream().filter(s -> s.getCompletionPercentage() != null)
                    .forEach(s -> accuracies.add(s.getCompletionPercentage().doubleValue()));
            daySpeaking.stream().filter(s -> s.getResultDiagues() != null && s.getResultDiagues().getPronunciationScore() != 0.0)
                    .forEach(s -> accuracies.add(s.getResultDiagues().getPronunciationScore()));
            dayPracticing.stream().filter(s -> s.getAccuracy() != null)
                    .forEach(s -> accuracies.add(s.getAccuracy()));
            
            double avgAccuracy = accuracies.isEmpty() ? 0.0 : 
                    accuracies.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            
            DailyProgress progress = DailyProgress.builder()
                    .date(date)
                    .studyTimeMinutes(totalMinutes)
                    .sessionsCompleted((int)sessionsCompleted)
                    .averageAccuracy(avgAccuracy)
                    .listeningMinutes(listeningMinutes)
                    .speakingMinutes(speakingMinutes)
                    .writingMinutes(writingMinutes)
                    .readingMinutes(readingMinutes)
                    .practicingMinutes(practicingMinutes)
                    .dailyGoalAchieved(totalMinutes >= 60)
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
}