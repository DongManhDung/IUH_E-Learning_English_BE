package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.entity.ListeningSession;
import com.fit.progresstrackingservice.entity.PracticingSession;
import com.fit.progresstrackingservice.entity.ReadingSession;
import com.fit.progresstrackingservice.repository.ListeningSessionRepository;
import com.fit.progresstrackingservice.repository.PracticingSessionRepository;
import com.fit.progresstrackingservice.repository.ReadingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProgressTrackingService {

    private final ReadingSessionRepository readingRepository;
    private final ListeningSessionRepository listeningRepository;
    private final PracticingSessionRepository practicingRepository;

    // Reading Progress Queries
    public List<ReadingSession> getUserReadingProgress(String userId) {
        try {
            return readingRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Failed to get reading progress for user: {}", userId, e);
            throw new RuntimeException("Failed to retrieve reading progress", e);
        }
    }

    public Optional<ReadingSession> getReadingSession(String userId, String sessionId) {
        try {
            return readingRepository.findByUserIdAndSessionId(userId, sessionId);
        } catch (Exception e) {
            log.error("Failed to get reading session: {} for user: {}", sessionId, userId, e);
            throw new RuntimeException("Failed to retrieve reading session", e);
        }
    }

    public List<ReadingSession> getReadingProgressByTest(String userId, String testId) {
        try {
            return readingRepository.findByUserIdAndTestId(userId, testId);
        } catch (Exception e) {
            log.error("Failed to get reading progress for test: {} and user: {}", testId, userId, e);
            throw new RuntimeException("Failed to retrieve reading progress by test", e);
        }
    }

    // Listening Progress Queries
    public List<ListeningSession> getUserListeningProgress(String userId) {
        try {
            return listeningRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Failed to get listening progress for user: {}", userId, e);
            throw new RuntimeException("Failed to retrieve listening progress", e);
        }
    }

    public Optional<ListeningSession> getListeningSession(String userId, String sessionId) {
        try {
            return listeningRepository.findByUserIdAndSessionId(userId, sessionId);
        } catch (Exception e) {
            log.error("Failed to get listening session: {} for user: {}", sessionId, userId, e);
            throw new RuntimeException("Failed to retrieve listening session", e);
        }
    }

    public List<ListeningSession> getListeningProgressByTest(String userId, String testId) {
        try {
            return listeningRepository.findByUserIdAndTestId(userId, testId);
        } catch (Exception e) {
            log.error("Failed to get listening progress for test: {} and user: {}", testId, userId, e);
            throw new RuntimeException("Failed to retrieve listening progress by test", e);
        }
    }

    // Practicing Progress Queries
    public List<PracticingSession> getUserPracticingProgress(String userId) {
        try {
            return practicingRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Failed to get practicing progress for user: {}", userId, e);
            throw new RuntimeException("Failed to retrieve practicing progress", e);
        }
    }

    public Optional<PracticingSession> getPracticingSession(String userId, String sessionId) {
        try {
            return practicingRepository.findByUserIdAndSessionId(userId, sessionId);
        } catch (Exception e) {
            log.error("Failed to get practicing session: {} for user: {}", sessionId, userId, e);
            throw new RuntimeException("Failed to retrieve practicing session", e);
        }
    }

    public List<PracticingSession> getPracticingProgressByActivity(String userId, String activityType) {
        try {
            return practicingRepository.findByUserIdAndActivityType(userId, activityType);
        } catch (Exception e) {
            log.error("Failed to get practicing progress for activity: {} and user: {}", activityType, userId, e);
            throw new RuntimeException("Failed to retrieve practicing progress by activity", e);
        }
    }

    // Aggregate Statistics
    public ProgressSummary getUserProgressSummary(String userId) {
        try {
            List<ReadingSession> readingSessions = getUserReadingProgress(userId);
            List<ListeningSession> listeningSessions = getUserListeningProgress(userId);
            List<PracticingSession> practicingSessions = getUserPracticingProgress(userId);

            return ProgressSummary.builder()
                    .userId(userId)
                    .totalReadingSessions(readingSessions.size())
                    .totalListeningSessions(listeningSessions.size())
                    .totalPracticingSessions(practicingSessions.size())
                    .averageReadingAccuracy(calculateReadingAccuracy(readingSessions))
                    .averageListeningAccuracy(calculateListeningAccuracy(listeningSessions))
                    .averagePracticingAccuracy(calculatePracticingAccuracy(practicingSessions))
                    .totalTimeSpent(calculateTotalTimeSpent(readingSessions, listeningSessions, practicingSessions))
                    .lastActivity(findLastActivity(readingSessions, listeningSessions, practicingSessions))
                    .build();
        } catch (Exception e) {
            log.error("Failed to get progress summary for user: {}", userId, e);
            throw new RuntimeException("Failed to retrieve progress summary", e);
        }
    }

    private Double calculateReadingAccuracy(List<ReadingSession> sessions) {
        return sessions.stream()
                .mapToDouble(session -> session.getAccuracy() != null ? session.getAccuracy() : 0.0)
                .average()
                .orElse(0.0);
    }

    private Double calculateListeningAccuracy(List<ListeningSession> sessions) {
        return sessions.stream()
                .mapToDouble(session -> session.getAccuracy() != null ? session.getAccuracy() : 0.0)
                .average()
                .orElse(0.0);
    }

    private Double calculatePracticingAccuracy(List<PracticingSession> sessions) {
        return sessions.stream()
                .mapToDouble(session -> session.getAccuracy() != null ? session.getAccuracy() : 0.0)
                .average()
                .orElse(0.0);
    }

    private Long calculateTotalTimeSpent(List<ReadingSession> reading, 
                                          List<ListeningSession> listening, 
                                          List<PracticingSession> practicing) {
        long totalTime = 0L;
        
        totalTime += reading.stream()
                .mapToLong(s -> s.getTimeSpentSeconds() != null ? s.getTimeSpentSeconds() : 0L)
                .sum();
        
        totalTime += listening.stream()
                .mapToLong(s -> s.getTimeSpentSeconds() != null ? s.getTimeSpentSeconds() : 0L)
                .sum();
        
        totalTime += practicing.stream()
                .mapToLong(s -> s.getTimeSpentSeconds() != null ? s.getTimeSpentSeconds() : 0L)
                .sum();
        
        return totalTime;
    }

    private LocalDateTime findLastActivity(List<ReadingSession> reading, 
                                         List<ListeningSession> listening, 
                                         List<PracticingSession> practicing) {
        LocalDateTime lastActivity = null;
        
        for (ReadingSession session : reading) {
            if (session.getEndTime() != null) {
                if (lastActivity == null || session.getEndTime().isAfter(lastActivity)) {
                    lastActivity = session.getEndTime();
                }
            }
        }
        
        for (ListeningSession session : listening) {
            if (session.getEndTime() != null) {
                if (lastActivity == null || session.getEndTime().isAfter(lastActivity)) {
                    lastActivity = session.getEndTime();
                }
            }
        }
        
        for (PracticingSession session : practicing) {
            if (session.getEndTime() != null) {
                if (lastActivity == null || session.getEndTime().isAfter(lastActivity)) {
                    lastActivity = session.getEndTime();
                }
            }
        }
        
        return lastActivity;
    }
}