package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.entity.ListeningSession;
import com.fit.progresstrackingservice.repository.ListeningSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service để xử lý logic nghiệp vụ cho Listening Session
 * Chức năng chính: lưu trữ, truy vấn và phân tích tiến độ học listening của user
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ListeningSessionService {
    
    private final ListeningSessionRepository listeningSessionRepository;
    
    /**
     * Lưu thông tin session listening từ RabbitMQ message
     * Dùng cho việc nhận message từ listening-service
     */
    public ListeningSession saveSession(ListeningSession session) {
        try {
            log.info("Đang lưu listening session cho user: {}, test: {}", 
                    session.getUserId(), session.getTestId());
            return listeningSessionRepository.save(session);
        } catch (Exception e) {
            log.error("Lỗi khi lưu listening session: {}", e.getMessage());
            throw new RuntimeException("Không thể lưu listening session", e);
        }
    }
    
    /**
     * Lưu hoặc cập nhật session listening từ RabbitMQ message
     * Kiểm tra xem session đã tồn tại chưa, nếu có thì cập nhật, nếu chưa thì tạo mới
     */
    public ListeningSession saveOrUpdateSession(ListeningSession session) {
        try {
            log.info("Đang lưu/cập nhật listening session cho user: {}, test: {}", 
                    session.getUserId(), session.getTestId());
            
            // Kiểm tra session đã tồn tại chưa
            Optional<ListeningSession> existingSession = listeningSessionRepository.findById(session.getId());
            
            if (existingSession.isPresent()) {
                // Cập nhật session hiện tại
                ListeningSession existing = existingSession.get();
                existing.setScore(session.getScore());
                existing.setIsCompleted(session.getIsCompleted());
                existing.setCompletedAt(session.getCompletedAt());
                existing.setCorrectAnswers(session.getCorrectAnswers());
                existing.setTotalQuestions(session.getTotalQuestions());
                existing.setDifficulty(session.getDifficulty());
                
                log.info("Cập nhật listening session có sẵn: {}", session.getId());
                return listeningSessionRepository.save(existing);
            } else {
                // Tạo session mới
                log.info("Tạo listening session mới: {}", session.getId());
                return listeningSessionRepository.save(session);
            }
        } catch (Exception e) {
            log.error("Lỗi khi lưu/cập nhật listening session: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể lưu/cập nhật listening session", e);
        }
    }
    
    /**
     * Lấy tất cả session listening của một user
     * Dùng để hiển thị lịch sử học tập
     */
    public List<ListeningSession> getSessionsByUserId(Long userId) {
        try {
            return listeningSessionRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy listening sessions của user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu listening sessions", e);
        }
    }
    
    /**
     * Lấy thông tin một session cụ thể
     */
    public Optional<ListeningSession> getSessionById(Long sessionId) {
        try {
            return listeningSessionRepository.findById(sessionId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy listening session {}: {}", sessionId, e.getMessage());
            return Optional.empty();
        }
    }
    
    /**
     * Lấy các session listening trong khoảng thời gian
     * Dùng để tạo báo cáo tiến độ theo ngày/tuần/tháng
     */
    public List<ListeningSession> getSessionsByUserAndDateRange(Long userId, 
                                                               LocalDateTime startDate, 
                                                               LocalDateTime endDate) {
        try {
            return listeningSessionRepository.findByUserIdAndCompletedAtBetween(userId, startDate, endDate);
        } catch (Exception e) {
            log.error("Lỗi khi lấy listening sessions theo thời gian cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }
    
    /**
     * Tính toán độ chính xác trung bình của user trong listening
     * Quan trọng để đánh giá năng lực nghe hiểu
     */
    public Double calculateAverageAccuracy(Long userId) {
        try {
            List<ListeningSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            
            double totalAccuracy = sessions.stream()
                    .filter(session -> session.getAccuracyPercent() != null)
                    .mapToDouble(ListeningSession::getAccuracyPercent)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getAccuracyPercent() != null)
                    .count();
                    
            return validSessions > 0 ? totalAccuracy / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính độ chính xác trung bình cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Tính tổng thời gian học listening của user
     * Dùng để theo dõi effort và động lực học tập
     */
    public Long calculateTotalStudyTime(Long userId) {
        try {
            List<ListeningSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTimeSpent() != null)
                    .mapToLong(ListeningSession::getTimeSpent)
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng thời gian học cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Đếm số bài test đã hoàn thành
     * Quan trọng để theo dõi tiến độ học tập
     */
    public Long countCompletedTests(Long userId) {
        try {
            List<ListeningSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> "COMPLETED".equals(session.getStatus()))
                    .count();
        } catch (Exception e) {
            log.error("Lỗi khi đếm bài test hoàn thành cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Lấy điểm số cao nhất của user
     * Dùng để khuyến khích và theo dõi cải thiện
     */
    public Double getHighestScore(Long userId) {
        try {
            List<ListeningSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getScore() != null)
                    .mapToDouble(ListeningSession::getScore)
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy điểm cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Lấy các session gần đây nhất
     * Dùng để hiển thị hoạt động học tập gần đây
     */
    public List<ListeningSession> getRecentSessions(Long userId, int limit) {
        try {
            return listeningSessionRepository.findTopByUserIdOrderByCompletedAtDesc(userId, limit);
        } catch (Exception e) {
            log.error("Lỗi khi lấy session gần đây cho user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu session gần đây", e);
        }
    }
    
    /**
     * Xóa session listening (soft delete bằng cách đánh dấu status)
     * Quan trọng để duy trì tính toàn vẹn dữ liệu
     */
    public boolean deleteSession(Long sessionId, Long userId) {
        try {
            Optional<ListeningSession> sessionOpt = getSessionById(sessionId);
            if (sessionOpt.isPresent() && sessionOpt.get().getUserId().equals(userId)) {
                listeningSessionRepository.deleteById(sessionId);
                log.info("Đã xóa listening session {} của user {}", sessionId, userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi khi xóa listening session {}: {}", sessionId, e.getMessage());
            return false;
        }
    }
}