package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.entity.WritingSession;
import com.fit.progresstrackingservice.repository.WritingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service để xử lý logic nghiệp vụ cho Writing Session
 * Chức năng chính: quản lý tiến độ luyện viết, phân tích kỹ năng writing
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WritingSessionService {
    
    private final WritingSessionRepository writingSessionRepository;
    
    /**
     * Lưu thông tin session writing từ RabbitMQ message
     * Nhận từ writing-service khi user hoàn thành bài viết
     */
    public WritingSession saveSession(WritingSession session) {
        try {
            log.info("Đang lưu writing session cho user: {}, writing: {}", 
                    session.getUserId(), session.getWritingId());
            return writingSessionRepository.save(session);
        } catch (Exception e) {
            log.error("Lỗi khi lưu writing session: {}", e.getMessage());
            throw new RuntimeException("Không thể lưu writing session", e);
        }
    }
    
    /**
     * Lưu hoặc cập nhật session writing từ RabbitMQ message
     * Kiểm tra xem session đã tồn tại chưa, nếu có thì cập nhật, nếu chưa thì tạo mới
     */
    public WritingSession saveOrUpdateSession(WritingSession session) {
        try {
            log.info("Đang lưu/cập nhật writing session cho user: {}, writing: {}", 
                    session.getUserId(), session.getWritingId());
            
            // Kiểm tra session đã tồn tại chưa
            Optional<WritingSession> existingSession = writingSessionRepository.findById(session.getId());
            
            if (existingSession.isPresent()) {
                // Cập nhật session hiện tại
                WritingSession existing = existingSession.get();
                existing.setScore(session.getScore());
                existing.setIsCompleted(session.getIsCompleted());
                existing.setCompletedAt(session.getCompletedAt());
                existing.setWordCount(session.getWordCount());
                existing.setWritingTime(session.getWritingTime());
                existing.setDifficultyLevel(session.getDifficultyLevel());
                existing.setGrammarScore(session.getGrammarScore());
                existing.setVocabularyScore(session.getVocabularyScore());
                existing.setStructureScore(session.getStructureScore());
                
                log.info("Cập nhật writing session có sẵn: {}", session.getId());
                return writingSessionRepository.save(existing);
            } else {
                // Tạo session mới
                log.info("Tạo writing session mới: {}", session.getId());
                return writingSessionRepository.save(session);
            }
        } catch (Exception e) {
            log.error("Lỗi khi lưu/cập nhật writing session: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể lưu/cập nhật writing session", e);
        }
    }
    
    /**
     * Lấy tất cả session writing của user
     * Dùng để theo dõi tiến độ luyện viết tổng thể
     */
    public List<WritingSession> getSessionsByUserId(Long userId) {
        try {
            return writingSessionRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy writing sessions của user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu writing sessions", e);
        }
    }
    
    /**
     * Lấy session theo ID
     */
    public Optional<WritingSession> getSessionById(Long sessionId) {
        try {
            return writingSessionRepository.findById(sessionId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy writing session {}: {}", sessionId, e.getMessage());
            return Optional.empty();
        }
    }
    
    /**
     * Lấy sessions trong khoảng thời gian
     * Quan trọng để tạo báo cáo tiến độ writing theo thời gian
     */
    public List<WritingSession> getSessionsByUserAndDateRange(Long userId, 
                                                             LocalDateTime startDate, 
                                                             LocalDateTime endDate) {
        try {
            return writingSessionRepository.findByUserIdAndCompletedAtBetween(userId, startDate, endDate);
        } catch (Exception e) {
            log.error("Lỗi khi lấy writing sessions theo thời gian cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }
    
    /**
     * Lấy sessions theo writing type để phân tích kỹ năng
     * Giúp xác định user mạnh ở loại writing nào (essay, email, story...)
     */
    public List<WritingSession> getSessionsByUserAndType(Long userId, String writingType) {
        try {
            return writingSessionRepository.findByUserIdAndWritingType(userId, writingType);
        } catch (Exception e) {
            log.error("Lỗi khi lấy writing sessions theo type cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo writing type", e);
        }
    }
    
    /**
     * Tính điểm grammar trung bình
     * Quan trọng để đánh giá kỹ năng ngữ pháp trong writing
     */
    public Double calculateAverageGrammarScore(Long userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            
            double totalScore = sessions.stream()
                    .filter(session -> session.getGrammarScore() != null)
                    .mapToDouble(WritingSession::getGrammarScore)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getGrammarScore() != null)
                    .count();
                    
            return validSessions > 0 ? totalScore / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính điểm grammar trung bình cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Tính điểm vocabulary trung bình
     * Đánh giá khả năng sử dụng từ vựng trong writing
     */
    public Double calculateAverageVocabularyScore(Long userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            
            double totalScore = sessions.stream()
                    .filter(session -> session.getVocabularyScore() != null)
                    .mapToDouble(WritingSession::getVocabularyScore)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getVocabularyScore() != null)
                    .count();
                    
            return validSessions > 0 ? totalScore / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính điểm vocabulary trung bình cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Tính điểm tổng thể trung bình
     * Đánh giá tổng quan kỹ năng writing
     */
    public Double calculateAverageOverallScore(Long userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            
            double totalScore = sessions.stream()
                    .filter(session -> session.getOverallScore() != null)
                    .mapToDouble(WritingSession::getOverallScore)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getOverallScore() != null)
                    .count();
                    
            return validSessions > 0 ? totalScore / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính điểm tổng thể trung bình cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Đếm số bài writing đã hoàn thành
     * Quan trọng để theo dõi progress và động lực
     */
    public Long countCompletedWritings(Long userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
                    .count();
        } catch (Exception e) {
            log.error("Lỗi khi đếm bài writing hoàn thành cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Tính tổng số từ đã viết
     * Theo dõi output và volume của user trong writing
     */
    public Long calculateTotalWordsWritten(Long userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getWordCount() != null)
                    .mapToLong(WritingSession::getWordCount)
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng số từ viết cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Tính tổng thời gian viết
     * Dùng để theo dõi effort và tạo thói quen writing
     */
    public Long calculateTotalWritingTime(Long userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTimeSpent() != null)
                    .mapToLong(WritingSession::getTimeSpent)
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng thời gian viết cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Lấy điểm cao nhất để khuyến khích user
     */
    public Double getHighestOverallScore(Long userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getOverallScore() != null)
                    .mapToDouble(WritingSession::getOverallScore)
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy điểm cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Lấy sessions gần đây nhất
     */
    public List<WritingSession> getRecentSessions(Long userId, int limit) {
        try {
            return writingSessionRepository.findTopByUserIdOrderByCompletedAtDesc(userId, limit);
        } catch (Exception e) {
            log.error("Lỗi khi lấy writing session gần đây cho user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu session gần đây", e);
        }
    }
    
    /**
     * Phân tích xu hướng cải thiện writing theo thời gian
     * Quan trọng để đưa ra feedback và động lực cho user
     */
    public Double calculateWritingImprovementTrend(Long userId, int days) {
        try {
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(days);
            
            List<WritingSession> recentSessions = getSessionsByUserAndDateRange(userId, startDate, endDate);
            
            if (recentSessions.size() < 2) {
                return 0.0;
            }
            
            // So sánh điểm trung bình nửa đầu và nửa cuối
            int midPoint = recentSessions.size() / 2;
            
            double firstHalfAvg = recentSessions.stream()
                    .limit(midPoint)
                    .filter(session -> session.getOverallScore() != null)
                    .mapToDouble(WritingSession::getOverallScore)
                    .average()
                    .orElse(0.0);
                    
            double secondHalfAvg = recentSessions.stream()
                    .skip(midPoint)
                    .filter(session -> session.getOverallScore() != null)
                    .mapToDouble(WritingSession::getOverallScore)
                    .average()
                    .orElse(0.0);
                    
            return secondHalfAvg - firstHalfAvg;
        } catch (Exception e) {
            log.error("Lỗi khi tính xu hướng cải thiện writing cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Xóa writing session
     */
    public boolean deleteSession(Long sessionId, Long userId) {
        try {
            Optional<WritingSession> sessionOpt = getSessionById(sessionId);
            if (sessionOpt.isPresent() && sessionOpt.get().getUserId().equals(userId)) {
                writingSessionRepository.deleteById(sessionId);
                log.info("Đã xóa writing session {} của user {}", sessionId, userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi khi xóa writing session {}: {}", sessionId, e.getMessage());
            return false;
        }
    }
}