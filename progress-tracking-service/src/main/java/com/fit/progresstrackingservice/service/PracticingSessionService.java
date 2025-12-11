package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.dto.stats.AnalyticStatsDTO;
import com.fit.progresstrackingservice.entity.PracticingSession;
import com.fit.progresstrackingservice.repository.PracticingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service để xử lý logic nghiệp vụ cho Practicing Session
 * Chức năng chính: quản lý tiến độ luyện tập từ vựng, ngữ pháp, câu và video
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PracticingSessionService {
    
    private final PracticingSessionRepository practicingSessionRepository;
    
    /**
     * Lưu thông tin session practicing từ RabbitMQ message
     * Nhận từ practicing-service khi user hoàn thành bài tập
     */
    public PracticingSession saveSession(PracticingSession session) {
        try {
            log.info("Đang lưu practicing session cho user: {}, activity: {} - {}", 
                    session.getUserId(), session.getActivityType(), session.getActivityId());
            return practicingSessionRepository.save(session);
        } catch (Exception e) {
            log.error("Lỗi khi lưu practicing session: {}", e.getMessage());
            throw new RuntimeException("Không thể lưu practicing session", e);
        }
    }
    
    /**
     * Lưu hoặc cập nhật session practicing từ RabbitMQ message
     * Kiểm tra xem session đã tồn tại chưa, nếu có thì cập nhật, nếu chưa thì tạo mới
     */
    public PracticingSession saveOrUpdateSession(PracticingSession session) {
        try {
            log.info("Đang lưu/cập nhật practicing session cho user: {}, activity: {} - {}", 
                    session.getUserId(), session.getActivityType(), session.getActivityId());
            
            // Kiểm tra session đã tồn tại chưa
            Optional<PracticingSession> existingSession = practicingSessionRepository.findById(session.getId());
            
            if (existingSession.isPresent()) {
                // Cập nhật session hiện tại
                PracticingSession existing = existingSession.get();
                existing.setAccuracy(session.getAccuracy());
                existing.setIsCompleted(session.getIsCompleted());
                existing.setEndTime(session.getEndTime());
                existing.setCorrectAnswers(session.getCorrectAnswers());
                existing.setTotalQuestions(session.getTotalQuestions());
                existing.setDifficulty(session.getDifficulty());
                existing.setTimeSpentSeconds(session.getTimeSpentSeconds());
                existing.setCompletionPercentage(session.getCompletionPercentage());

                
                log.info("Cập nhật practicing session có sẵn: {}", session.getId());
                return practicingSessionRepository.save(existing);
            } else {
                // Tạo session mới
                log.info("Tạo practicing session mới: {}", session.getId());
                return practicingSessionRepository.save(session);
            }
        } catch (Exception e) {
            log.error("Lỗi khi lưu/cập nhật practicing session: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể lưu/cập nhật practicing session", e);
        }
    }
    
    /**
     * Lấy tất cả session practicing của user
     */
    public List<PracticingSession> getSessionsByUserId(String userId) {
        try {
            return practicingSessionRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy practicing sessions của user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu practicing sessions", e);
        }
    }
    
    /**
     * Lấy session theo ID
     */
    public Optional<PracticingSession> getSessionById(Long sessionId) {
        try {
            return practicingSessionRepository.findById(sessionId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy practicing session {}: {}", sessionId, e.getMessage());
            return Optional.empty();
        }
    }
    
    /**
     * Lấy sessions trong khoảng thời gian
     * Quan trọng cho việc theo dõi tiến độ luyện tập hàng ngày
     */
    public List<PracticingSession> getSessionsByUserAndDateRange(String userId,
                                                                LocalDateTime startDate, 
                                                                LocalDateTime endDate) {
        try {
            return practicingSessionRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        } catch (Exception e) {
            log.error("Lỗi khi lấy practicing sessions theo thời gian cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }
    
    /**
     * Lấy sessions theo loại hoạt động
     * Giúp phân tích user mạnh ở loại nào: word, grammar, sentence, video
     */
    public List<PracticingSession> getSessionsByUserAndActivityType(String userId, String activityType) {
        try {
            return practicingSessionRepository.findByUserIdAndActivityType(userId, activityType);
        } catch (Exception e) {
            log.error("Lỗi khi lấy practicing sessions theo activity type cho user {}: {}", 
                     userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo activity type", e);
        }
    }
    

    /**
     * Tính độ chính xác trung bình tổng thể
     * Đánh giá kỹ năng làm bài tập tổng quan
     */
    public Double calculateOverallAccuracy(String userId) {
        try {
            List<PracticingSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            
            double totalAccuracy = sessions.stream()
                    .filter(session -> session.getAccuracy() != null)
                    .mapToDouble(PracticingSession::getAccuracy)
                    .sum();
                    
            long validSessions = sessions.stream()
                    .filter(session -> session.getAccuracy() != null)
                    .count();
                    
            return validSessions > 0 ? totalAccuracy / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính độ chính xác tổng thể cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Tính độ chính xác theo loại hoạt động
     * Quan trọng để xác định điểm mạnh/yếu của user
     */
    public Map<String, Double> calculateAccuracyByActivityType(String userId) {
        try {
            List<PracticingSession> sessions = getSessionsByUserId(userId);
            
            return sessions.stream()
                    .filter(session -> session.getAccuracy() != null && session.getActivityType() != null)
                    .collect(Collectors.groupingBy(
                            PracticingSession::getActivityType,
                            Collectors.averagingDouble(PracticingSession::getAccuracy)
                    ));
        } catch (Exception e) {
            log.error("Lỗi khi tính accuracy theo activity type cho user {}: {}", userId, e.getMessage());
            return Map.of();
        }
    }
    
    /**
     * Tính độ chính xác theo loại bài tập
     * Giúp xác định user làm tốt loại exercise nào
     */
    public Map<String, Double> calculateAccuracyByExerciseType(String userId) {
        try {
            List<PracticingSession> sessions = getSessionsByUserId(userId);
            
            return sessions.stream()
                    .filter(session -> session.getAccuracy() != null && session.getExerciseType() != null)
                    .collect(Collectors.groupingBy(
                            PracticingSession::getExerciseType,
                            Collectors.averagingDouble(PracticingSession::getAccuracy)
                    ));
        } catch (Exception e) {
            log.error("Lỗi khi tính accuracy theo exercise type cho user {}: {}", userId, e.getMessage());
            return Map.of();
        }
    }
    
    /**
     * Đếm tổng số bài tập đã hoàn thành
     */
    public Long countCompletedExercises(String userId) {
        try {
            List<PracticingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
                    .count();
        } catch (Exception e) {
            log.error("Lỗi khi đếm bài tập hoàn thành cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    public List<PracticingSession> getSessionsByUserAndDaterecent(String userId, int limit){
        try{
            LocalDateTime end = LocalDateTime.now();
            LocalDateTime start=end.minusDays(limit);
            return practicingSessionRepository.findByUserIdAndDateRange(userId, start, end);
        }catch (Exception e){
            throw  new RuntimeException("not found userId with limit: " + limit);
        }
    }
    
    /**
     * Đếm số bài tập hoàn thành theo loại hoạt động
     * Theo dõi tiến độ từng skill cụ thể
     */
    public Map<String, Long> countCompletedByActivityType(String userId) {
        try {
            List<PracticingSession> sessions = getSessionsByUserId(userId);
            
            return sessions.stream()
                    .filter(session -> session.getIsCompleted() != null && 
                                     session.getIsCompleted() && 
                                     session.getActivityType() != null)
                    .collect(Collectors.groupingBy(
                            PracticingSession::getActivityType,
                            Collectors.counting()
                    ));
        } catch (Exception e) {
            log.error("Lỗi khi đếm completed theo activity type cho user {}: {}", userId, e.getMessage());
            return Map.of();
        }
    }
    
    /**
     * Tính tổng thời gian luyện tập
     * Theo dõi effort và dedication của user
     */
    public Long calculateTotalPracticeTime(String userId) {
        try {
            List<PracticingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTimeSpentSeconds() != null)
                    .mapToLong(PracticingSession::getTimeSpentSeconds)
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng thời gian luyện tập cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Tính tổng số câu hỏi đã trả lời
     * Đo lường volume học tập của user
     */
    public Long calculateTotalQuestionsAnswered(String userId) {
        try {
            List<PracticingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTotalQuestions() != null)
                    .mapToLong(PracticingSession::getTotalQuestions)
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng số câu hỏi cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    
    /**
     * Tính tổng số câu trả lời đúng
     */
    public Long calculateTotalCorrectAnswers(String userId) {
        try {
            List<PracticingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getCorrectAnswers() != null)
                    .mapToLong(PracticingSession::getCorrectAnswers)
                    .sum();
        } catch (Exception e) {
            log.error("Lỗi khi tính tổng số câu trả lời đúng cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    

    /**
     * Phân tích xu hướng cải thiện theo thời gian
     * Quan trọng để động viên và đưa ra lời khuyên
     */
    public Double calculateAccuracyTrend(String userId, int days) {
        try {
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(days);
            
            List<PracticingSession> recentSessions = getSessionsByUserAndDateRange(userId, startDate, endDate);
            
            if (recentSessions.size() < 2) {
                return 0.0;
            }
            
            // So sánh accuracy trung bình nửa đầu và nửa cuối
            int midPoint = recentSessions.size() / 2;
            
            double firstHalfAvg = recentSessions.stream()
                    .limit(midPoint)
                    .filter(session -> session.getAccuracy() != null)
                    .mapToDouble(PracticingSession::getAccuracy)
                    .average()
                    .orElse(0.0);
                    
            double secondHalfAvg = recentSessions.stream()
                    .skip(midPoint)
                    .filter(session -> session.getAccuracy() != null)
                    .mapToDouble(PracticingSession::getAccuracy)
                    .average()
                    .orElse(0.0);
                    
            return secondHalfAvg - firstHalfAvg;
        } catch (Exception e) {
            log.error("Lỗi khi tính xu hướng accuracy cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Lấy accuracy cao nhất để khuyến khích
     */
    public Double getHighestAccuracy(String userId) {
        try {
            List<PracticingSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getAccuracy() != null)
                    .mapToDouble(PracticingSession::getAccuracy)
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy accuracy cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Xóa practicing session
     */
    public boolean deleteSession(Long sessionId, String userId) {
        try {
            Optional<PracticingSession> sessionOpt = getSessionById(sessionId);
            if (sessionOpt.isPresent() && sessionOpt.get().getUserId().equals(userId)) {
                practicingSessionRepository.deleteById(sessionId);
                log.info("Đã xóa practicing session {} của user {}", sessionId, userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi khi xóa practicing session {}: {}", sessionId, e.getMessage());
            return false;
        }
    }
    public AnalyticStatsDTO getUserStats(String userId) {
        try {
            // Tính toán các thống kê
            Double avgAccuracy = calculateOverallAccuracy(userId);
            Long completedDialogues = countCompletedExercises(userId);
            Long totalTime = calculateTotalCorrectAnswers(userId);
            Double highestAccuracy = getHighestAccuracy(userId);
            Double improvementTrend = calculateAccuracyTrend(userId,30);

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
    
    /**
     * Xóa sessions theo userId, activityType, activityId, exerciseType
     * @return số lượng sessions đã xóa
     */
    public int deleteSessionsByFilters(String userId, String activityType, Long activityId, String exerciseType) {
        try {
            log.info("Xóa sessions cho user: {}, activityType: {}, activityId: {}, exerciseType: {}", 
                userId, activityType, activityId, exerciseType);
            
            // Lấy tất cả sessions của user
            List<PracticingSession> allSessions = practicingSessionRepository.findByUserId(userId);
            
            // Filter sessions theo các điều kiện
            List<PracticingSession> sessionsToDelete = allSessions.stream()
                .filter(session -> session.getActivityType().equals(activityType))
                .filter(session -> session.getActivityId().equals(activityId))
                .filter(session -> session.getExerciseType().equals(exerciseType))
                .collect(Collectors.toList());
            
            // Xóa từng session
            int deletedCount = 0;
            for (PracticingSession session : sessionsToDelete) {
                try {
                    practicingSessionRepository.delete(session);
                    deletedCount++;
                    log.debug("Đã xóa session ID: {}", session.getId());
                } catch (Exception e) {
                    log.error("Lỗi khi xóa session ID {}: {}", session.getId(), e.getMessage());
                }
            }
            
            log.info("Đã xóa {} sessions cho user {}", deletedCount, userId);
            return deletedCount;
            
        } catch (Exception e) {
            log.error("Lỗi khi xóa practicing sessions: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể xóa practicing sessions", e);
        }
    }
}