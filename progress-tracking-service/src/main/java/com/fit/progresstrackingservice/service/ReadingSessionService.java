package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.entity.ReadingSession;
import com.fit.progresstrackingservice.repository.ReadingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
                    session.getUserId(), session.getPassageId());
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
                    session.getUserId(), session.getPassageId());
            
            // Kiểm tra session đã tồn tại chưa
            Optional<ReadingSession> existingSession = readingSessionRepository.findById(session.getId());
            
            if (existingSession.isPresent()) {
                // Cập nhật session hiện tại
                ReadingSession existing = existingSession.get();
                existing.setScore(session.getScore());
                existing.setIsCompleted(session.getIsCompleted());
                existing.setCompletedAt(session.getCompletedAt());
                existing.setCorrectAnswers(session.getCorrectAnswers());
                existing.setTotalQuestions(session.getTotalQuestions());
                existing.setReadingTime(session.getReadingTime());
                existing.setDifficultyLevel(session.getDifficultyLevel());
                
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
     * Lấy tất cả session reading của user
     * Dùng để theo dõi tiến độ đọc hiểu tổng thể
     */
    public List<ReadingSession> getSessionsByUserId(Long userId) {
        try {
            return readingSessionRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading sessions của user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu reading sessions", e);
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
    public List<ReadingSession> getSessionsByUserAndDateRange(Long userId, 
                                                             LocalDateTime startDate, 
                                                             LocalDateTime endDate) {
        try {
            return readingSessionRepository.findByUserIdAndCompletedAtBetween(userId, startDate, endDate);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading sessions theo thời gian cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }
    
    /**
     * Lấy sessions theo difficulty level
     * Giúp phân tích user đọc tốt ở mức độ nào
     */
    public List<ReadingSession> getSessionsByUserAndDifficulty(Long userId, String difficulty) {
        try {
            return readingSessionRepository.findByUserIdAndDifficulty(userId, difficulty);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading sessions theo difficulty cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo difficulty", e);
        }
    }
    
    /**
     * Lấy sessions theo genre
     * Phân tích user thích đọc thể loại gì
     */
    public List<ReadingSession> getSessionsByUserAndGenre(Long userId, String genre) {
        try {
            return readingSessionRepository.findByUserIdAndGenre(userId, genre);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading sessions theo genre cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo genre", e);
        }
    }
    
    /**
     * Tính điểm comprehension trung bình
     * Đánh giá khả năng hiểu nội dung reading
     */
    public Double calculateAverageComprehensionScore(Long userId) {
        try {
            List<ReadingSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            
            double totalScore = sessions.stream()
                    .filter(session -> session.getComprehensionScore() != null)
                    .mapToDouble(ReadingSession::getComprehensionScore)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getComprehensionScore() != null)
                    .count();
                    
            return validSessions > 0 ? totalScore / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính điểm comprehension trung bình cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Tính tốc độ đọc trung bình (words per minute)
     * Quan trọng để đánh giá fluency trong reading
     */
    public Double calculateAverageReadingSpeed(Long userId) {
        try {
            List<ReadingSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            
            double totalSpeed = sessions.stream()
                    .filter(session -> session.getReadingSpeed() != null)
                    .mapToDouble(ReadingSession::getReadingSpeed)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getReadingSpeed() != null)
                    .count();
                    
            return validSessions > 0 ? totalSpeed / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính tốc độ đọc trung bình cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Đếm số bài đọc đã hoàn thành
     * Theo dõi volume và consistency trong reading
     */
    public Long countCompletedReadings(Long userId) {
        try {
            List<ReadingSession> sessions = getSessionsByUserId(userId);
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
    public Long calculateTotalReadingTime(Long userId) {
        try {
            List<ReadingSession> sessions = getSessionsByUserId(userId);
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
     * Tính tổng số từ đã đọc
     * Đo lường reading volume của user
     */
    public Long calculateTotalWordsRead(Long userId) {
        try {
            List<ReadingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getWordCount() != null)
                    .mapToLong(ReadingSession::getWordCount)
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng số từ đã đọc cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Lấy điểm comprehension cao nhất để khuyến khích
     */
    public Double getHighestComprehensionScore(Long userId) {
        try {
            List<ReadingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getComprehensionScore() != null)
                    .mapToDouble(ReadingSession::getComprehensionScore)
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy điểm comprehension cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Lấy tốc độ đọc cao nhất
     */
    public Double getHighestReadingSpeed(Long userId) {
        try {
            List<ReadingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getReadingSpeed() != null)
                    .mapToDouble(ReadingSession::getReadingSpeed)
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy tốc độ đọc cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Lấy sessions gần đây nhất
     */
    public List<ReadingSession> getRecentSessions(Long userId, int limit) {
        try {
            return readingSessionRepository.findTopByUserIdOrderByCompletedAtDesc(userId, limit);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading session gần đây cho user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu session gần đây", e);
        }
    }
    
    /**
     * Phân tích xu hướng cải thiện reading theo thời gian
     * Quan trọng để đưa ra feedback và động lực
     */
    public Double calculateReadingImprovementTrend(Long userId, int days) {
        try {
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(days);
            
            List<ReadingSession> recentSessions = getSessionsByUserAndDateRange(userId, startDate, endDate);
            
            if (recentSessions.size() < 2) {
                return 0.0;
            }
            
            // So sánh comprehension score trung bình nửa đầu và nửa cuối
            int midPoint = recentSessions.size() / 2;
            
            double firstHalfAvg = recentSessions.stream()
                    .limit(midPoint)
                    .filter(session -> session.getComprehensionScore() != null)
                    .mapToDouble(ReadingSession::getComprehensionScore)
                    .average()
                    .orElse(0.0);
                    
            double secondHalfAvg = recentSessions.stream()
                    .skip(midPoint)
                    .filter(session -> session.getComprehensionScore() != null)
                    .mapToDouble(ReadingSession::getComprehensionScore)
                    .average()
                    .orElse(0.0);
                    
            return secondHalfAvg - firstHalfAvg;
        } catch (Exception e) {
            log.error("Lỗi khi tính xu hướng cải thiện reading cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Phân tích xu hướng cải thiện tốc độ đọc
     */
    public Double calculateSpeedImprovementTrend(Long userId, int days) {
        try {
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(days);
            
            List<ReadingSession> recentSessions = getSessionsByUserAndDateRange(userId, startDate, endDate);
            
            if (recentSessions.size() < 2) {
                return 0.0;
            }
            
            int midPoint = recentSessions.size() / 2;
            
            double firstHalfAvg = recentSessions.stream()
                    .limit(midPoint)
                    .filter(session -> session.getReadingSpeed() != null)
                    .mapToDouble(ReadingSession::getReadingSpeed)
                    .average()
                    .orElse(0.0);
                    
            double secondHalfAvg = recentSessions.stream()
                    .skip(midPoint)
                    .filter(session -> session.getReadingSpeed() != null)
                    .mapToDouble(ReadingSession::getReadingSpeed)
                    .average()
                    .orElse(0.0);
                    
            return secondHalfAvg - firstHalfAvg;
        } catch (Exception e) {
            log.error("Lỗi khi tính xu hướng cải thiện tốc độ đọc cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Xóa reading session
     */
    public boolean deleteSession(Long sessionId, Long userId) {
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
}