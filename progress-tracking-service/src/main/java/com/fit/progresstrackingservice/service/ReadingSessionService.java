package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.dto.stats.AnalyticStatsDTO;
import com.fit.progresstrackingservice.entity.ReadingSession;
import com.fit.progresstrackingservice.repository.ReadingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service để xử lý logic nghiệp vụ cho Reading Session
 * Chức năng chính: quản lý tiến độ đọc hiểu, phân tích kỹ năng reading
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReadingSessionService {
    
    private final ReadingSessionRepository readingSessionRepository;
    
    /**
     * Lưu thông tin session reading từ RabbitMQ message
     * Nhận từ reading-service khi user hoàn thành bài đọc
     */
    public ReadingSession saveSession(ReadingSession session) {
        try {
            log.info("Đang lưu reading session cho user: {}, passage: {}", 
                    session.getUserId());
            return readingSessionRepository.save(session);
        } catch (Exception e) {
            log.error("Lỗi khi lưu reading session: {}", e.getMessage());
            throw new RuntimeException("Không thể lưu reading session", e);
        }
    }
    
    /**
     * Lưu hoặc cập nhật session reading từ RabbitMQ message
     * Kiểm tra xem session đã tồn tại chưa, nếu có thì cập nhật, nếu chưa thì tạo mới
     */
    public ReadingSession saveOrUpdateSession(ReadingSession session) {
        try {
            log.info("Đang lưu/cập nhật reading session cho user: {}, passage: {}", 
                    session.getUserId());
            
            // Kiểm tra session đã tồn tại chưa
            Optional<ReadingSession> existingSession = readingSessionRepository.findById(session.getId());
            
            if (existingSession.isPresent()) {
                // Cập nhật session hiện tại
                ReadingSession existing = existingSession.get();
                existing.setStatus(session.getStatus());
                existing.setIsCompleted(session.getIsCompleted());
                existing.setCompletedAt(session.getCompletedAt());
                existing.setCorrectAnswers(session.getCorrectAnswers());
                existing.setTotalQuestions(session.getTotalQuestions());
                existing.setCorrectAnswers(session.getCorrectAnswers());
                existing.setTimeSpentSeconds(session.getTimeSpentSeconds());
                existing.setTimeSpent(session.getTimeSpent());
                existing.setAccuracy(session.getAccuracy());
                existing.setCompletionPercentage(session.getCompletionPercentage());
                
                log.info("Cập nhật reading session có sẵn: {}", session.getId());
                return readingSessionRepository.save(existing);
            } else {
                // Tạo session mới
                log.info("Tạo reading session mới: {}", session.getId());
                return readingSessionRepository.save(session);
            }
        } catch (Exception e) {
            log.error("Lỗi khi lưu/cập nhật reading session: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể lưu/cập nhật reading session", e);
        }
    }
    

    
    /**
     * Lấy session theo ID
     */
    public Optional<ReadingSession> getSessionById(Long sessionId) {
        try {
            return readingSessionRepository.findById(sessionId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading session {}: {}", sessionId, e.getMessage());
            return Optional.empty();
        }
    }
    
    /**
     * Lấy sessions trong khoảng thời gian
     * Quan trọng để tạo báo cáo tiến độ reading theo thời gian
     */
    public List<ReadingSession> getSessionsByUserAndDateRange(String userId,
                                                              int limit) {
        LocalDateTime startDate= LocalDateTime.now();
        LocalDateTime endDate=startDate.minusDays(limit);
        try {
            return readingSessionRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading sessions theo thời gian cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }
    public List<ReadingSession> getSessionsByUserAndDateRange(String userId,
                                                              LocalDateTime start,LocalDateTime end) {

        try {
            return readingSessionRepository.findByUserIdAndDateRange(userId, start, end);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading sessions theo thời gian cho user {}: {}",
                    userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }

    


    
    /**
     * Tính điểm comprehension trung bình
     * Đánh giá khả năng hiểu nội dung reading
     */
    public Double calculateAverageComprehensionScore(String userId) {
        try {
            List<ReadingSession> sessions = readingSessionRepository.findByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            double totalScore = sessions.stream()
                    .filter(session -> session.getAccuracy() != null)
                    .mapToDouble(ReadingSession::getAccuracy)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getAccuracy() != null)
                    .count();
                    
            return validSessions > 0 ? totalScore / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính điểm comprehension trung bình cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    

    
    /**
     * Đếm số bài đọc đã hoàn thành
     * Theo dõi volume và consistency trong reading
     */
    public Long countCompletedReadings(String userId) {
        try {
            List<ReadingSession> sessions = readingSessionRepository.findByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
                    .count();
        } catch (Exception e) {
            log.error("Lỗi khi đếm bài đọc hoàn thành cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Tính tổng thời gian đọc
     * Theo dõi effort và dedication trong reading
     */
    public Long calculateTotalReadingTime(String userId) {
        try {
            List<ReadingSession> sessions = readingSessionRepository.findByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTimeSpent() != null)
                    .mapToLong(ReadingSession::getTimeSpent)
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng thời gian đọc cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    

    /**
     * Lấy điểm comprehension cao nhất để khuyến khích
     */
    public Double getHighestComprehensionScore(String userId) {
        try {
            List<ReadingSession> sessions = readingSessionRepository.findByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTotalQuestions() != null)
                    .mapToDouble(ReadingSession::getTotalQuestions)
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy điểm comprehension cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    


    
    /**
     * Phân tích xu hướng cải thiện reading theo thời gian
     * Quan trọng để đưa ra feedback và động lực
     */
    public Double calculateReadingImprovementTrend(String userId, int days) {
        try {

            
            List<ReadingSession> recentSessions = getSessionsByUserAndDateRange(userId, days);
            
            if (recentSessions.size() < 2) {
                return 0.0;
            }
            
            // So sánh comprehension score trung bình nửa đầu và nửa cuối
            int midPoint = recentSessions.size() / 2;
            
            double firstHalfAvg = recentSessions.stream()
                    .limit(midPoint)
                    .filter(session -> session.getAccuracy() != null)
                    .mapToDouble(ReadingSession::getAccuracy)
                    .average()
                    .orElse(0.0);
                    
            double secondHalfAvg = recentSessions.stream()
                    .skip(midPoint)
                    .filter(session -> session.getAccuracy() != null)
                    .mapToDouble(ReadingSession::getAccuracy)
                    .average()
                    .orElse(0.0);
                    
            return secondHalfAvg - firstHalfAvg;
        } catch (Exception e) {
            log.error("Lỗi khi tính xu hướng cải thiện reading cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }

    /**
     * Xóa reading session
     */
    public boolean deleteSession(Long sessionId, String userId) {
        try {
            Optional<ReadingSession> sessionOpt = getSessionById(sessionId);
            if (sessionOpt.isPresent() && sessionOpt.get().getUserId().equals(userId)) {
                readingSessionRepository.deleteById(sessionId);
                log.info("Đã xóa reading session {} của user {}", sessionId, userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi khi xóa reading session {}: {}", sessionId, e.getMessage());
            return false;
        }
    }
    public AnalyticStatsDTO getUserStats(String userId) {
        try {
            // Tính toán các thống kê
            Double avgAccuracy = calculateAverageComprehensionScore(userId);
            Long completedDialogues = countCompletedReadings(userId);
            Long totalTime = calculateTotalReadingTime(userId);
            Double highestAccuracy = getHighestComprehensionScore(userId);
            Double improvementTrend = calculateReadingImprovementTrend(userId,30);

            AnalyticStatsDTO stats = AnalyticStatsDTO.builder()
                    .userId(userId)
                    .averageAccuracy(avgAccuracy)
                    .completedCount(completedDialogues)
                    .totalTimeSeconds(totalTime)
                    .highestAccuracy(highestAccuracy)
                    .improvementTrend(improvementTrend)
                    .build();

            return stats;

        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê writing cho user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Not found stats with writing",e);
        }
    }
}