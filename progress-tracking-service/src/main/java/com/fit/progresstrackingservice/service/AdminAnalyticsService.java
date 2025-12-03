package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.dto.response.*;
import com.fit.progresstrackingservice.entity.*;
import com.fit.progresstrackingservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * Service quản lý analytics cho Admin
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminAnalyticsService {
    

    private final ListeningSessionToeicRepository listeningRepository;
    private final SpeakingSessionToeicRepository speakingRepository;
    private final WritingSessionRepository writingRepository;
    private final ReadingSessionToeicRepository readingRepository;
    private final PracticingSessionRepository practicingRepository;
    
    /**
     * Lấy tổng quan hệ thống
     */
    public SystemOverviewDTO getSystemOverview() {
        log.info("Generating system overview for admin...");
        
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(7);
        LocalDate monthStart = today.minusDays(30);
        
        // Lấy tất cả sessions
        List<ListeningToeicSession> listeningSessions=listeningRepository.getAllListeningSessions();
        List<SpeakingToeicSession> speakingSessions = speakingRepository.getAllSpeakingSessions();
        List<WritingSession> writingSessions = writingRepository.getAllWritingSessions();
        List<ReadingToeicSession> readingSessions = readingRepository.getAllReadingSessions();
        List<PracticingSession> practicingSessions = practicingRepository.getAllPracticingSessions();
        
        // Tính unique users
        Set<String> allUsers = new HashSet<>();
        Set<String> usersToday = new HashSet<>();
        Set<String> usersThisWeek = new HashSet<>();
        Set<String> usersThisMonth = new HashSet<>();
        
        long totalSessions = 0L;
        long sessionsToday = 0L;
        long sessionsWeek = 0L;
        long sessionsMonth = 0L;
        
        long totalStudyTime = 0L;
        long studyTimeToday = 0L;
        long studyTimeWeek = 0L;
        long studyTimeMonth = 0L;
        
        // Process listening sessions
        for (ListeningToeicSession session : listeningSessions) {
            // Skip sessions without completedAt
            if (session.getCompletedAt() == null || session.getUserId() == null) {
                continue;
            }
            
            allUsers.add(session.getUserId());
            totalSessions++;
            totalStudyTime += (session.getTimeSpent() != null ? session.getTimeSpent() : 0L);
            
            LocalDate sessionDate = session.getCompletedAt().toLocalDate();
            
            if (sessionDate.equals(today)) {
                usersToday.add(session.getUserId());
                sessionsToday++;
                studyTimeToday += (session.getTimeSpent() != null ? session.getTimeSpent() : 0L);
            }
            if (!sessionDate.isBefore(weekStart)) {
                usersThisWeek.add(session.getUserId());
                sessionsWeek++;
                studyTimeWeek += (session.getTimeSpent() != null ? session.getTimeSpent() : 0L);
            }
            if (!sessionDate.isBefore(monthStart)) {
                usersThisMonth.add(session.getUserId());
                sessionsMonth++;
                studyTimeMonth += (session.getTimeSpent() != null ? session.getTimeSpent() : 0L);
            }
        }
        
        // Process other sessions similarly
        long[] accumulatedStats = new long[8];
        processGenericSessions(speakingSessions, allUsers, usersToday, usersThisWeek, usersThisMonth,
                today, weekStart, monthStart, 
                stats -> {
                    System.arraycopy(stats, 0, accumulatedStats, 0, 8);
                });
        
        totalSessions += accumulatedStats[0];
        sessionsToday += accumulatedStats[1];
        sessionsWeek += accumulatedStats[2];
        sessionsMonth += accumulatedStats[3];
        totalStudyTime += accumulatedStats[4];
        studyTimeToday += accumulatedStats[5];
        studyTimeWeek += accumulatedStats[6];
        studyTimeMonth += accumulatedStats[7];
        
        // Build skill distribution
        SkillDistributionDTO skillDistribution = buildSkillDistribution(
                listeningSessions, speakingSessions, writingSessions, 
                readingSessions, practicingSessions);
        
        // Get daily activity trend (30 days)
        List<DailyActivityDTO> dailyTrend = generateDailyActivityTrend(30);

        return SystemOverviewDTO.builder()
                .totalUsers((long) allUsers.size())
                .activeUsersToday((long) usersToday.size())
                .activeUsersThisWeek((long) usersThisWeek.size())
                .activeUsersThisMonth((long) usersThisMonth.size())
                .totalSessionsCompleted(totalSessions)
                .sessionsCompletedToday(sessionsToday)
                .sessionsCompletedThisWeek(sessionsWeek)
                .sessionsCompletedThisMonth(sessionsMonth)
                .totalStudyTimeSeconds(totalStudyTime)
                .studyTimeToday(studyTimeToday)
                .studyTimeThisWeek(studyTimeWeek)
                .studyTimeThisMonth(studyTimeMonth)
                .skillDistribution(skillDistribution)
                .topUsersByStudyTime(Collections.emptyList()) // TODO: implement
                .topUsersByAccuracy(Collections.emptyList())
                .topUsersByStreak(Collections.emptyList())
                .dailyActivityTrend(dailyTrend)
                .generatedAt(now)
                .build();
    }
    
    /**
     * Lấy thống kê hoạt động theo khoảng thời gian
     */
    public ActivityStatsDTO getActivityStats(LocalDate startDate, LocalDate endDate) {
        log.info("Getting activity stats from {} to {}", startDate, endDate);
        
        // Implementation here
        return ActivityStatsDTO.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalUsers(0L)
                .totalSessions(0L)
                .totalStudyTimeSeconds(0L)
                .averageAccuracy(0.0)
                .sessionsBySkill(new HashMap<>())
                .studyTimeBySkill(new HashMap<>())
                .sessionsByLevel(new HashMap<>())
                .userGrowthRate(0.0)
                .activityGrowthRate(0.0)
                .build();
    }
    
    /**
     * Lấy thống kê engagement
     */
    public UserEngagementDTO getUserEngagement() {
        log.info("Getting user engagement metrics...");
        
        return UserEngagementDTO.builder()
                .dailyActiveUsersRate(0.0)
                .weeklyActiveUsersRate(0.0)
                .monthlyActiveUsersRate(0.0)
                .day1RetentionRate(0.0)
                .day7RetentionRate(0.0)
                .day30RetentionRate(0.0)
                .highlyEngagedUsers(0L)
                .moderatelyEngagedUsers(0L)
                .lowEngagedUsers(0L)
                .inactiveUsers(0L)
                .averageSessionsPerUser(0.0)
                .averageStudyTimePerUser(0.0)
                .averageStreakPerUser(0.0)
                .build();
    }

    
    private void processGenericSessions(List<?> sessions, Set<String> allUsers,
                                       Set<String> usersToday, Set<String> usersWeek, Set<String> usersMonth,
                                       LocalDate today, LocalDate weekStart, LocalDate monthStart,
                                       SessionStatsConsumer consumer) {
        // Generic session processing logic
        long[] stats = new long[8]; // total, today, week, month for sessions and study time
        
        for (Object session : sessions) {
            String userId = null;
            LocalDateTime createdAt = null;
            Long duration = 0L;
            
            if (session instanceof SpeakingToeicSession) {
                SpeakingToeicSession s = (SpeakingToeicSession) session;
                userId = s.getUserId();
                createdAt = s.getCompletedAt();
                duration = 30L;
            } else if (session instanceof WritingSession) {
                WritingSession s = (WritingSession) session;
                userId = s.getUserId();
                createdAt = s.getCompletedAt();
                duration = 30L;
            } else if (session instanceof ReadingToeicSession) {
                ReadingToeicSession s = (ReadingToeicSession) session;
                userId = s.getUserId();
                createdAt = s.getEndTime();
                duration = 60L;
            } else if (session instanceof PracticingSession) {
                PracticingSession s = (PracticingSession) session;
                userId = s.getUserId();
                createdAt = s.getEndTime();
                duration = 0L;
            }
            
            if (userId != null && createdAt != null) {
                allUsers.add(userId);
                stats[0]++; // total sessions
                stats[4] += duration != null ? duration : 0L; // total study time
                
                try {
                    LocalDate sessionDate = createdAt.toLocalDate();
                
                if (sessionDate.equals(today)) {
                    usersToday.add(userId);
                    stats[1]++;
                    stats[5] += duration != null ? duration : 0L;
                }
                if (!sessionDate.isBefore(weekStart)) {
                    usersWeek.add(userId);
                    stats[2]++;
                    stats[6] += duration != null ? duration : 0L;
                }
                if (!sessionDate.isBefore(monthStart)) {
                    usersMonth.add(userId);
                    stats[3]++;
                    stats[7] += duration != null ? duration : 0L;
                }
                } catch (Exception e) {
                    log.warn("Skipping session due to date error: {}", e.getMessage());
                }
            }
        }
        
        consumer.accept(stats);
    }
    
    @FunctionalInterface
    private interface SessionStatsConsumer {
        void accept(long[] stats);
    }
    
    private SkillDistributionDTO buildSkillDistribution(
            List<ListeningToeicSession> listening,
            List<SpeakingToeicSession> speaking,
            List<WritingSession> writing,
            List<ReadingToeicSession> reading,
            List<PracticingSession> practicing) {
        
        return SkillDistributionDTO.builder()
                .listeningSessionsCount((long) listening.size())
                .listeningTotalTimeSeconds(listening.stream()
                        .mapToLong(s -> s.getTimeSpent() != null ? s.getTimeSpent() : 0L).sum())
                .listeningAverageAccuracy(listening.stream()
                        .filter(s -> s.getCompletionPercentage() != null)
                        .mapToDouble(ListeningToeicSession::getCompletionPercentage)
                        .average().orElse(0.0))
                
                .speakingSessionsCount((long) speaking.size())
                .speakingTotalTimeSeconds(speaking.stream()
                        .mapToLong(s -> {
                            if (s.getStartTime() != null && s.getCompletedAt() != null) {
                                return java.time.Duration.between(s.getStartTime(), s.getCompletedAt()).getSeconds();
                            }
                            return 0L;
                        }).sum())
                .speakingAverageAccuracy(speaking.stream()
                        .filter(s -> s.getResultDiagues() != null)
                        .mapToDouble(s -> s.getResultDiagues().getOverallScore())
                        .average().orElse(0.0))
                
                .writingSessionsCount((long) writing.size())
                .writingTotalTimeSeconds(writing.stream()
                        .mapToLong(s -> s.getTimeSpentSeconds() != null ? s.getTimeSpentSeconds() : 0L).sum())
                .writingAverageScore(writing.stream()
                        .filter(s -> s.getTotalScore() != null)
                        .mapToDouble(WritingSession::getTotalScore)
                        .average().orElse(0.0))
                
                .readingSessionsCount((long) reading.size())
                .readingTotalTimeSeconds(reading.stream()
                        .mapToLong(s -> s.getTimeSpentSeconds() != null ? s.getTimeSpentSeconds() : 0L).sum())
                .readingAverageAccuracy(reading.stream()
                        .filter(s -> s.getCompletionPercentage() != null)
                        .mapToDouble(ReadingToeicSession::getCompletionPercentage)
                        .average().orElse(0.0))
                
                .practicingSessionsCount((long) practicing.size())
                .practicingTotalTimeSeconds(practicing.stream()
                        .mapToLong(s -> s.getTimeSpentSeconds() != null ? s.getTimeSpentSeconds() : 0L).sum())
                .practicingAverageAccuracy(practicing.stream()
                        .filter(s -> s.getCompletionPercentage() != null)
                        .mapToDouble(PracticingSession::getCompletionPercentage)
                        .average().orElse(0.0))
                .build();
    }
    
    private List<DailyActivityDTO> generateDailyActivityTrend(int days) {
        List<DailyActivityDTO> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            trend.add(DailyActivityDTO.builder()
                    .date(date)
                    .activeUsers(0L)
                    .sessionsCompleted(0L)
                    .studyTimeSeconds(0L)
                    .averageAccuracy(0.0)
                    .build());
        }
        
        return trend;
    }
}
