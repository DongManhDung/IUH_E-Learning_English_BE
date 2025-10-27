package com.fit.progresstrackingservice.service;


import com.fit.progresstrackingservice.entity.SpeakingToeicSession;
import com.fit.progresstrackingservice.repository.SpeakingSessionToeicRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpeakingToeicSessionService {

    private final SpeakingSessionToeicRepository speakingSessionToeicRepository;

    public SpeakingToeicSession saveSession(SpeakingToeicSession session) {
        try {
            log.info("Đang lưu speaking session cho user: {}",
                    session.getUserId());
            return speakingSessionToeicRepository.save(session);
        } catch (Exception e) {
            log.error("Lỗi khi lưu speaking session: {}", e.getMessage());
            throw new RuntimeException("Không thể lưu speaking session", e);
        }
    }
    /**
     * Tính điểm accuracy trung bình trong speaking
     * Quan trọng để đánh giá khả năng phát âm của user
     */
    public Double calculateAverageAccuracy(String userId) {
        try {
            List<SpeakingToeicSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }

            double totalAccuracy = sessions.stream()
                    .filter(session -> session.getResultDiagues().getPronunciationScore()!=0.0)
                    .mapToDouble(session->session.getResultDiagues().getPronunciationScore())
                    .sum();

            long validSessions = sessions.stream()
                    .filter(session -> session.getResultDiagues().getPronunciationScore()!=0.0)
                    .count();

            return validSessions > 0 ? totalAccuracy / validSessions : 0.0;
        } catch (Exception e) {
            log.error("Lỗi khi tính độ chính xác trung bình speaking cho user {}: {}",
                    userId, e.getMessage());
            return 0.0;
        }
    }


    /**
     * Lưu hoặc cập nhật session speaking từ RabbitMQ message
     * Kiểm tra xem session đã tồn tại chưa, nếu có thì cập nhật, nếu chưa thì tạo mới
     */
    public SpeakingToeicSession saveOrUpdateSession(SpeakingToeicSession session) {
        try {
            log.info("Đang lưu/cập nhật speaking session cho user: {}",
                    session.getUserId());

            // Kiểm tra session đã tồn tại chưa
            Optional<SpeakingToeicSession> existingSession = speakingSessionToeicRepository.findIncompleteSessionByUserIdAndQuestionId(session.getUserId(),session.getQuestionId());
            if (existingSession.isPresent()) {
                SpeakingToeicSession existing = existingSession.get();

                // Kiểm tra khoảng thời gian giữa startTime và completedAt
                boolean shouldUpdate = false;

                if (existing.getStartTime() != null && session.getCompletedAt() != null) {
                    Duration duration = Duration.between(existing.getStartTime(), session.getCompletedAt());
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
                    existing.setCompletedAt(session.getCompletedAt());

                    existing.setStatus(session.getStatus());


                    if (session.getResultDiagues() != null ) {
                        existing.setResultDiagues(session.getResultDiagues());
                    }

                    log.info("Cập nhật speaking session có sẵn: {}", existing.getId());
                    return speakingSessionToeicRepository.save(existing);
                } else {
                    // Tạo session mới vì thời gian vượt quá 1 giờ
                    log.info("Tạo speaking session mới do vượt quá thời gian cho phép");
                    return speakingSessionToeicRepository.save(session);
                }
            } else {
                // Tạo session mới
                log.info("Tạo speaking session mới: {}", session.getId());
                return speakingSessionToeicRepository.save(session);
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
    public List<SpeakingToeicSession> getSessionsByUserId(String userId) {
        try {
            return speakingSessionToeicRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking sessions của user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu speaking sessions", e);
        }
    }

    /**
     * Lấy session theo ID
     */
    public Optional<SpeakingToeicSession> getSessionById(Long sessionId) {
        try {
            return speakingSessionToeicRepository.findById(sessionId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking session {}: {}", sessionId, e.getMessage());
            return Optional.empty();
        }
    }






    /**
     * Đếm số dialogue đã hoàn thành
     * Quan trọng để theo dõi progress và động lực học
     */
    public Long countCompletedDialogues(String userId) {
        try {
            List<SpeakingToeicSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getCompletedAt() != null)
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
    public Long calculateTotalSpeakingTime(String userId) {
        try {
            List<SpeakingToeicSession> sessions = getSessionsByUserId(userId);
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
    public Double getHighestAccuracy(String userId) {
        try {
            List<SpeakingToeicSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getResultDiagues() != null
                            && session.getResultDiagues().getPronunciationScore() != 0.0)
                    .mapToDouble(session -> session.getResultDiagues().getPronunciationScore())
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy accuracy cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }



    /**
     * Phân tích xu hướng cải thiện speaking theo thời gian
     * Quan trọng để đưa ra feedback động lực cho user
     */
    public Double calculateImprovementTrend(String userId, int days) {
        try {
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(days);

            List<SpeakingToeicSession> recentSessions = speakingSessionToeicRepository.findCompletedSessionsByDateRange(userId, startDate, endDate);

            if (recentSessions.size() < 2) {
                return 0.0;
            }

            // Tính accuracy trung bình của nửa đầu và nửa cuối
            int midPoint = recentSessions.size() / 2;

            double firstHalfAvg = recentSessions.stream()
                    .limit(midPoint)
                    .filter(session -> session.getResultDiagues().getPronunciationScore() != 0.0)
                    .mapToDouble(session -> session.getResultDiagues().getPronunciationScore())
                    .average()
                    .orElse(0.0);

            double secondHalfAvg = recentSessions.stream()
                    .skip(midPoint)
                    .filter(session -> session.getResultDiagues().getPronunciationScore() != 0.0)
                    .mapToDouble(session -> session.getResultDiagues().getPronunciationScore())
                    .average()
                    .orElse(0.0);

            return secondHalfAvg - firstHalfAvg; // Positive = improvement, Negative = decline
        } catch (Exception e) {
            log.error("Lỗi khi tính xu hướng cải thiện speaking cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }
    public List<SpeakingToeicSession> getRecentSessions(String userId,int limit) {
        LocalDateTime  now = LocalDateTime.now();
        LocalDateTime end= now.minusDays(limit);
        try{
            return speakingSessionToeicRepository.findCompletedSessionsByDateRange(userId, now, end);

        }catch (Exception e){
            throw new RuntimeException("no found session recents",e);
        }
    }

    public List<SpeakingToeicSession> getSessionsByUserAndDateRange(String userId, LocalDateTime start,LocalDateTime end){
        try{
            return speakingSessionToeicRepository.findByUserIdAndCompletedAtBetween(userId, start, end);
        }catch (Exception e){
            throw new RuntimeException("khong the lqay du lieu",e);
        }
    }
    /**
     * Xóa speaking session
     */
    public boolean deleteSession(Long sessionId, String userId) {
        try {
            Optional<SpeakingToeicSession> sessionOpt = getSessionById(sessionId);
            if (sessionOpt.isPresent() && sessionOpt.get().getUserId().equals(userId)) {
                speakingSessionToeicRepository.deleteById(sessionId);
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
