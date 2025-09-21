package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.entity.SpeakingSession;
import com.fit.progresstrackingservice.repository.SpeakingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service để xử lý logic nghiệp vụ cho Speaking Session
 * Chức năng chính: quản lý tiến độ luyện nói, phân tích khả năng giao tiếp
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SpeakingSessionService {
    
    private final SpeakingSessionRepository speakingSessionRepository;
    
    /**
     * Lưu thông tin session speaking từ RabbitMQ message
     * Nhận từ speaking-service khi user hoàn thành dialogue
     */
    public SpeakingSession saveSession(SpeakingSession session) {
        try {
            log.info("Đang lưu speaking session cho user: {}, topic: {}, dialogue: {}", 
                    session.getUserId(), session.getTopicId(), session.getDialogueId());
            return speakingSessionRepository.save(session);
        } catch (Exception e) {
            log.error("Lỗi khi lưu speaking session: {}", e.getMessage());
            throw new RuntimeException("Không thể lưu speaking session", e);
        }
    }
    
    /**
     * Lưu hoặc cập nhật session speaking từ RabbitMQ message
     * Kiểm tra xem session đã tồn tại chưa, nếu có thì cập nhật, nếu chưa thì tạo mới
     */
    public SpeakingSession saveOrUpdateSession(SpeakingSession session) {
        try {
            log.info("Đang lưu/cập nhật speaking session cho user: {}, topic: {}, dialogue: {}", 
                    session.getUserId(), session.getTopicId(), session.getDialogueId());
            
            // Kiểm tra session đã tồn tại chưa
            Optional<SpeakingSession> existingSession = speakingSessionRepository.findById(session.getId());
            
            if (existingSession.isPresent()) {
                // Cập nhật session hiện tại
                SpeakingSession existing = existingSession.get();
                existing.setStatus(session.getStatus());
                existing.setIsCompleted(session.getIsCompleted());
                existing.setCompletedAt(session.getCompletedAt());
                existing.setPronunciationScore(session.getPronunciationScore());
                existing.setAccuracyPercent(session.getAccuracyPercent());
                existing.setDifficulty(session.getDifficulty());
                
                log.info("Cập nhật speaking session có sẵn: {}", session.getId());
                return speakingSessionRepository.save(existing);
            } else {
                // Tạo session mới
                log.info("Tạo speaking session mới: {}", session.getId());
                return speakingSessionRepository.save(session);
            }
        } catch (Exception e) {
            log.error("Lỗi khi lưu/cập nhật speaking session: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể lưu/cập nhật speaking session", e);
        }
    }
    
    /**
     * Lấy tất cả session speaking của user
     * Dùng để theo dõi tiến độ luyện nói tổng thể
     */
    public List<SpeakingSession> getSessionsByUserId(Long userId) {
        try {
            return speakingSessionRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking sessions của user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu speaking sessions", e);
        }
    }
    
    /**
     * Lấy session theo ID
     */
    public Optional<SpeakingSession> getSessionById(Long sessionId) {
        try {
            return speakingSessionRepository.findById(sessionId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking session {}: {}", sessionId, e.getMessage());
            return Optional.empty();
        }
    }
    
    /**
     * Lấy sessions của user trong khoảng thời gian
     * Quan trọng để tạo báo cáo tiến độ theo thời gian
     */
    public List<SpeakingSession> getSessionsByUserAndDateRange(Long userId, 
                                                              LocalDateTime startDate, 
                                                              LocalDateTime endDate) {
        try {
            return speakingSessionRepository.findByUserIdAndCompletedAtBetween(userId, startDate, endDate);
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking sessions theo thời gian cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }
    
    /**
     * Lấy sessions theo topic để theo dõi tiến độ từng chủ đề
     * Giúp user biết mình mạnh/yếu ở chủ đề nào
     */
    public List<SpeakingSession> getSessionsByUserAndTopic(Long userId, Long topicId) {
        try {
            return speakingSessionRepository.findByUserIdAndTopicId(userId, topicId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking sessions theo topic cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo topic", e);
        }
    }
    
    /**
     * Tính điểm accuracy trung bình trong speaking
     * Quan trọng để đánh giá khả năng phát âm của user
     */
    public Double calculateAverageAccuracy(Long userId) {
        try {
            List<SpeakingSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            
            double totalAccuracy = sessions.stream()
                    .filter(session -> session.getAccuracyPercent() != null)
                    .mapToDouble(SpeakingSession::getAccuracyPercent)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getAccuracyPercent() != null)
                    .count();
                    
            return validSessions > 0 ? totalAccuracy / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính độ chính xác trung bình speaking cho user {}: {}", 
                     userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Đếm số dialogue đã hoàn thành
     * Quan trọng để theo dõi progress và động lực học
     */
    public Long countCompletedDialogues(Long userId) {
        try {
            List<SpeakingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
                    .count();
        } catch (Exception e) {
            log.error("Lỗi khi đếm dialogue hoàn thành cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Tính tổng thời gian luyện speaking
     * Dùng để theo dõi effort và tạo thói quen học
     */
    public Long calculateTotalSpeakingTime(Long userId) {
        try {
            List<SpeakingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getStartTime() != null && session.getCompletedAt() != null)
                    .mapToLong(session -> {
                        try {
                            return java.time.Duration.between(
                                session.getStartTime(), 
                                session.getCompletedAt()
                            ).getSeconds();
                        } catch (Exception e) {
                            return 0L;
                        }
                    })
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng thời gian speaking cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Lấy accuracy cao nhất để khuyến khích user
     */
    public Double getHighestAccuracy(Long userId) {
        try {
            List<SpeakingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getAccuracyPercent() != null)
                    .mapToDouble(SpeakingSession::getAccuracyPercent)
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy accuracy cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Lấy sessions gần đây nhất
     * Hiển thị hoạt động speaking gần đây
     */
    public List<SpeakingSession> getRecentSessions(Long userId, int limit) {
        try {
            return speakingSessionRepository.findTopByUserIdOrderByCompletedAtDesc(userId, limit);
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking session gần đây cho user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu session gần đây", e);
        }
    }
    
    /**
     * Phân tích xu hướng cải thiện speaking theo thời gian
     * Quan trọng để đưa ra feedback động lực cho user
     */
    public Double calculateImprovementTrend(Long userId, int days) {
        try {
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(days);
            
            List<SpeakingSession> recentSessions = getSessionsByUserAndDateRange(userId, startDate, endDate);
            
            if (recentSessions.size() < 2) {
                return 0.0;
            }
            
            // Tính accuracy trung bình của nửa đầu và nửa cuối
            int midPoint = recentSessions.size() / 2;
            
            double firstHalfAvg = recentSessions.stream()
                    .limit(midPoint)
                    .filter(session -> session.getAccuracyPercent() != null)
                    .mapToDouble(SpeakingSession::getAccuracyPercent)
                    .average()
                    .orElse(0.0);
                    
            double secondHalfAvg = recentSessions.stream()
                    .skip(midPoint)
                    .filter(session -> session.getAccuracyPercent() != null)
                    .mapToDouble(SpeakingSession::getAccuracyPercent)
                    .average()
                    .orElse(0.0);
                    
            return secondHalfAvg - firstHalfAvg; // Positive = improvement, Negative = decline
        } catch (Exception e) {
            log.error("Lỗi khi tính xu hướng cải thiện speaking cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Xóa speaking session
     */
    public boolean deleteSession(Long sessionId, Long userId) {
        try {
            Optional<SpeakingSession> sessionOpt = getSessionById(sessionId);
            if (sessionOpt.isPresent() && sessionOpt.get().getUserId().equals(userId)) {
                speakingSessionRepository.deleteById(sessionId);
                log.info("Đã xóa speaking session {} của user {}", sessionId, userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi khi xóa speaking session {}: {}", sessionId, e.getMessage());
            return false;
        }
    }
}