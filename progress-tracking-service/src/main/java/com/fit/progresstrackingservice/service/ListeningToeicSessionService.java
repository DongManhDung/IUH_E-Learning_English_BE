package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.entity.ListeningToeicSession;
import com.fit.progresstrackingservice.repository.ListeningSessionToeicRepository;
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
public class ListeningToeicSessionService {
    private final ListeningSessionToeicRepository listeningSessionToeicRepository;

    /**
     * Lưu hoặc cập nhật session toeic listening từ RabbitMQ message
     * Kiểm tra xem session đã tồn tại chưa, nếu có thì cập nhật, nếu chưa thì tạo mới
     */
    public ListeningToeicSession saveOrUpdateSessionToeic(ListeningToeicSession session) {
        try {
            log.info("Đang lưu/cập nhật listening session cho user: {}, test: {}",
                    session.getUserId());

            // Kiểm tra session đã tồn tại chưa
            Optional<ListeningToeicSession> existingSession =
                    listeningSessionToeicRepository.findIncompleteSessionByUserIdAndPartName(
                            session.getUserId(), session.getPartName());

            if (existingSession.isPresent()) {
                ListeningToeicSession existing = existingSession.get();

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
                    existing.setScore(session.getScore());
                    existing.setCompletedAt(session.getCompletedAt());
                    existing.setCorrectAnswers(session.getCorrectAnswers());
                    existing.setTotalQuestions(session.getTotalQuestions());
                    existing.setStatus(session.getStatus());
                    existing.setWrongCount(session.getWrongCount());
                    existing.setCompletionPercentage(session.getCompletionPercentage());

                    if (session.getIncorrectQuestions() != null && session.getIncorrectQuestions().size() > 0) {
                        existing.setIncorrectQuestions(session.getIncorrectQuestions());
                    }

                    log.info("Cập nhật listening session có sẵn: {}", existing.getId());
                    return listeningSessionToeicRepository.save(existing);
                } else {
                    // Tạo session mới vì thời gian vượt quá 1 giờ
                    log.info("Tạo listening session mới do vượt quá thời gian cho phép");
                    return listeningSessionToeicRepository.save(session);
                }
            } else {
                // Tạo session mới
                log.info("Tạo listening session mới: {}", session.getId());
                return listeningSessionToeicRepository.save(session);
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
    public List<ListeningToeicSession> getSessionsByUserId(String userId) {
        try {
            return listeningSessionToeicRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy listening sessions của user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu listening sessions", e);
        }
    }

    /**
     * Lấy thông tin một session cụ thể
     */
    public Optional<ListeningToeicSession> getSessionById(Long sessionId) {
        try {
            return listeningSessionToeicRepository.findById(sessionId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy listening session {}: {}", sessionId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Lấy các session listening trong khoảng thời gian
     * Dùng để tạo báo cáo tiến độ theo ngày/tuần/tháng
     */
    public List<ListeningToeicSession> getSessionsByUserAndDateRange(String userId,
                                                                LocalDateTime startDate,
                                                                LocalDateTime endDate) {
        try {
            return listeningSessionToeicRepository.findByUserIdAndDateRange(userId, startDate, endDate);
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
    public Double calculateAverageAccuracy(String userId) {
        try {
            List<ListeningToeicSession> sessions = getSessionsByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }

            double totalAccuracy = sessions.stream()
                    .filter(session -> session.getCompletionPercentage() != null)
                    .mapToDouble(ListeningToeicSession::getCompletionPercentage)
                    .sum();

            long validSessions = sessions.stream()
                    .filter(session -> session.getCompletionPercentage() != null)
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
    public Long calculateTotalStudyTime(String userId) {
        try {
            List<ListeningToeicSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTimeSpent() != null)
                    .mapToLong(ListeningToeicSession::getTimeSpent)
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
    public Long countCompletedTests(String userId) {
        try {
            List<ListeningToeicSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> "COMPLETED".equals(session.getStatus()))
                    .count();
        } catch (Exception e) {
            log.error("Lỗi khi đếm bài test hoàn thành cho user {}: {}", userId, e.getMessage());
            return 0L;
        }
    }
    public List<ListeningToeicSession> getUserIdDateRecent(String userId, int limit){
        try{
            LocalDateTime end= LocalDateTime.now();
            LocalDateTime start=end.minusDays(limit);
            return listeningSessionToeicRepository.findByUserIdAndDateRange(userId, start, end);


        }catch (Exception e){
            throw new RuntimeException("not found userId with limit: " + limit);
        }
    }

    /**
     * Lấy điểm số cao nhất của user
     * Dùng để khuyến khích và theo dõi cải thiện
     */
    public Double getHighestScore(String userId) {
        try {
            List<ListeningToeicSession> sessions = getSessionsByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getScore() != null)
                    .mapToDouble(ListeningToeicSession::getScore)
                    .max()
                    .orElse(0.0);
        } catch (Exception e) {
            log.error("Lỗi khi lấy điểm cao nhất cho user {}: {}", userId, e.getMessage());
            return 0.0;
        }
    }


    /**
     * Xóa session listening (soft delete bằng cách đánh dấu status)
     * Quan trọng để duy trì tính toàn vẹn dữ liệu
     */
    public boolean deleteSession(Long sessionId, String userId) {
        try {
            Optional<ListeningToeicSession> sessionOpt = getSessionById(sessionId);
            if (sessionOpt.isPresent() && sessionOpt.get().getUserId().equals(userId)) {
                listeningSessionToeicRepository.deleteById(sessionId);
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
