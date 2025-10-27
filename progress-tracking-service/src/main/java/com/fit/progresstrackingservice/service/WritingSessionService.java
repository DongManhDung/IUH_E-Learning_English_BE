package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.dto.stats.AnalyticStatsDTO;
import com.fit.progresstrackingservice.entity.WritingSession;
import com.fit.progresstrackingservice.repository.WritingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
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
            Optional<WritingSession> existingSession = writingSessionRepository.findIncompleteSessionByUserIdAndWritingId(session.getUserId(),session.getWritingId());
            
            if (existingSession.isPresent()) {
                // Cập nhật session hiện tại

                WritingSession existing = existingSession.get();


                // Kiểm tra khoảng thời gian giữa startTime và completedAt
                boolean shouldUpdate = false;

                if (existing.getStartTime() != null && session.getEndTime() != null) {
                    Duration duration = Duration.between(existing.getStartTime(), session.getEndTime());
                    long hoursDifference = duration.toHours();

                    log.info("Khoảng thời gian từ start đến completed: {} giờ", hoursDifference);

                    // Nếu thời gian <= 1 giờ thì update, ngược lại tạo mới
                    if (hoursDifference <= 1) {
                        shouldUpdate = true;
                        log.info("Thời gian trong khoảng 1 giờ, tiến hành cập nhật session");
                    } else {
                        log.info("Thời gian vượt quá 1 giờ, sẽ tạo session mới");
                    }
                } else {
                    // Nếu không có đủ thông tin thời gian, mặc định update
                    shouldUpdate = true;
                    log.warn("Thiếu thông tin startTime hoặc completedAt, mặc định cập nhật session");
                }

                if (shouldUpdate) {
                    // Cập nhật session hiện tại
                    existing.setCommentEval(session.getCommentEval());
                    existing.setIsCompleted(session.getIsCompleted());
                    existing.setCompletedAt(session.getCompletedAt());
                    existing.setStatus(session.getStatus());
                    existing.setStrengths(session.getStrengths());
                    existing.setGrammaticalAccuracy(session.getGrammaticalAccuracy());
                    existing.setCompletedAt(session.getCompletedAt());
                    existing.setIsCompleted(session.getIsCompleted());
                    existing.setWeaknesses(session.getWeaknesses());
                    existing.setTotalScore(session.getTotalScore());
                    existing.setRewrittenContent(session.getRewrittenContent());



                    log.info("Cập nhật writing session có sẵn: {}", existing.getId());
                    return writingSessionRepository.save(existing);
                }
                else {
                    // Tạo session mới vì thời gian vượt quá 1 giờ
                    log.info("Tạo writing session mới do vượt quá thời gian cho phép");
                    return writingSessionRepository.save(session);
                }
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
    public List<WritingSession> getSessionsByUserId(String userId) {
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

    public  List<WritingSession> getSessionByUseIdAndRecent(String userId, int limit){
        try {
            LocalDateTime end=LocalDateTime.now();
            LocalDateTime start=LocalDateTime.now().minusDays(limit);
            return  writingSessionRepository.findCompletedSessionsByDateRange(userId,start,end);
        }
        catch (Exception e) {
            log.error("Lỗi khi lấy writing sessions theo thời gian cho user {}: {}",
                    userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }
    /**
     * Lấy sessions trong khoảng thời gian
     * Quan trọng để tạo báo cáo tiến độ writing theo thời gian
     */
    public List<WritingSession> getSessionsByUserAndDateRange(String userId,
                                                             LocalDateTime startDate, 
                                                             LocalDateTime endDate) {
        try {
            return writingSessionRepository.findCompletedSessionsByDateRange(userId, startDate, endDate);
        } catch (Exception e) {
            log.error("Lỗi khi lấy writing sessions theo thời gian cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }


    /**
     * Tính điểm tổng thể trung bình
     * Đánh giá tổng quan kỹ năng writing
     */
    public Double calculateAverageOverallScore(String userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            
            double totalScore = sessions.stream()
                    .filter(session -> session.getTotalScore() != null)
                    .mapToDouble(WritingSession::getTotalScore)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getTotalScore() != null)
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
    public Long countCompletedWritings(String userId) {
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
     * Tính tổng thời gian viết
     * Dùng để theo dõi effort và tạo thói quen writing
     */
    public Long calculateTotalWritingTime(String userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTimeSpentSeconds() != null)
                    .mapToLong(WritingSession::getTimeSpentSeconds)
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng thời gian viết cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Lấy điểm cao nhất để khuyến khích user
     */
    public Double getHighestOverallScore(String userId) {
        try {
            List<WritingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTotalScore() != null)
                    .mapToDouble(WritingSession::getTotalScore)
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy điểm cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }



    /**
     * Phân tích xu hướng cải thiện writing theo thời gian
     * Quan trọng để đưa ra feedback và động lực cho user
     */
    public Double calculateWritingImprovementTrend(String userId, int days) {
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
                    .filter(session -> session.getTotalScore() != null)
                    .mapToDouble(WritingSession::getTotalScore)
                    .average()
                    .orElse(0.0);
                    
            double secondHalfAvg = recentSessions.stream()
                    .skip(midPoint)
                    .filter(session -> session.getTotalScore() != null)
                    .mapToDouble(WritingSession::getTotalScore)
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
    public boolean deleteSession(Long sessionId, String userId) {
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
    public AnalyticStatsDTO getUserStats(String userId) {
        try {
            // Tính toán các thống kê
            Double avgAccuracy = calculateAverageOverallScore(userId);
            Long completedDialogues = countCompletedWritings(userId);
            Long totalTime = calculateTotalWritingTime(userId);
            Double highestAccuracy = getHighestOverallScore(userId);
            Double improvementTrend = calculateWritingImprovementTrend(userId,30);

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