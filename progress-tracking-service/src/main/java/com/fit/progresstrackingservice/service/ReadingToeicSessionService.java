package com.fit.progresstrackingservice.service;

import com.fit.progresstrackingservice.dto.stats.AnalyticStatsDTO;
import com.fit.progresstrackingservice.entity.ReadingToeicSession;
import com.fit.progresstrackingservice.repository.ReadingSessionToeicRepository;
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
public class ReadingToeicSessionService {
    private final ReadingSessionToeicRepository readingSessionToeicRepository;
    /**
     * Lưu hoặc cập nhật session reading từ RabbitMQ message
     * Kiểm tra xem session đã tồn tại chưa, nếu có thì cập nhật, nếu chưa thì tạo mới
     */
    public ReadingToeicSession saveOrUpdateSessionToeic(ReadingToeicSession session) {
        try {
            log.info("Đang lưu/cập nhật reading session cho user: {}, test: {}",
                    session.getUserId());

            // Kiểm tra session đã tồn tại chưa
            Optional<ReadingToeicSession> existingSession =readingSessionToeicRepository.findIncompleteSessionByUserIdAndItemIdAndSectionId(session.getUserId(), session.getItemId(), session.getSectionId());

            if (existingSession.isPresent()) {
                ReadingToeicSession existing = existingSession.get();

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
                    existing.setEndTime(session.getEndTime());
                    existing.setCorrectAnswers(session.getCorrectAnswers());
                    existing.setTotalQuestions(session.getTotalQuestions());
                    existing.setStatus(session.getStatus());
                    existing.setWrongCount(session.getWrongCount());
                    existing.setCompletionPercentage(session.getCompletionPercentage());

                    if (session.getIncorrectQuestions() != null && session.getIncorrectQuestions().size() > 0) {
                        existing.setIncorrectQuestions(session.getIncorrectQuestions());
                    }

                    log.info("Cập nhật Reading session có sẵn: {}", existing.getId());
                    return readingSessionToeicRepository.save(existing);
                } else {
                    // Tạo session mới vì thời gian vượt quá 1 giờ
                    log.info("Tạo Reading session mới do vượt quá thời gian cho phép");
                    return readingSessionToeicRepository.save(session);
                }
            } else {
                // Tạo session mới
                log.info("Tạo Reading session mới: {}", session.getId());
                return readingSessionToeicRepository.save(session);
            }
        } catch (Exception e) {
            log.error("Lỗi khi lưu/cập nhật Reading session: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể lưu/cập nhật Reading session", e);
        }
    }
    /**
     * Lấy session theo ID
     */
    public Optional<ReadingToeicSession> getSessionById(Long sessionId) {
        try {
            return readingSessionToeicRepository.findById(sessionId);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading session {}: {}", sessionId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Lấy sessions trong khoảng thời gian
     * Quan trọng để tạo báo cáo tiến độ reading theo thời gian
     */
    public List<ReadingToeicSession> getSessionsByUserAndDateRange(String userId,
                                                              int limit) {
        LocalDateTime startDate= LocalDateTime.now();
        LocalDateTime endDate=startDate.minusDays(limit);
        try {
            return readingSessionToeicRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading sessions theo thời gian cho user {}: {}",
                    userId, e.getMessage());
            throw new RuntimeException("Không thể lấy dữ liệu theo thời gian", e);
        }
    }
    public List<ReadingToeicSession> getSessionsByUserAndDateRange(String userId,
                                                              LocalDateTime start,LocalDateTime end) {

        try {
            return readingSessionToeicRepository.findByUserIdAndDateRange(userId, start, end);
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
            List<ReadingToeicSession> sessions = readingSessionToeicRepository.findByUserId(userId);
            if (sessions.isEmpty()) {
                return 0.0;
            }
            double totalScore = sessions.stream()
                    .filter(session -> session.getCompletionPercentage() != null)
                    .mapToDouble(ReadingToeicSession::getCompletionPercentage)
                    .sum();

            long validSessions = sessions.stream()
                    .filter(session -> session.getCompletionPercentage() != null)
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
            List<ReadingToeicSession> sessions = readingSessionToeicRepository.findByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getEndTime() != null)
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
            List<ReadingToeicSession> sessions = readingSessionToeicRepository.findByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTimeSpentSeconds() != null)
                    .mapToLong(ReadingToeicSession::getTimeSpentSeconds)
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
            List<ReadingToeicSession> sessions = readingSessionToeicRepository.findByUserId(userId);
            return sessions.stream()
                    .filter(session -> session.getTotalQuestions() != null)
                    .mapToDouble(ReadingToeicSession::getTotalQuestions)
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


            List<ReadingToeicSession> recentSessions = getSessionsByUserAndDateRange(userId, days);

            if (recentSessions.size() < 2) {
                return 0.0;
            }

            // So sánh comprehension score trung bình nửa đầu và nửa cuối
            int midPoint = recentSessions.size() / 2;

            double firstHalfAvg = recentSessions.stream()
                    .limit(midPoint)
                    .filter(session -> session.getCompletionPercentage() != null)
                    .mapToDouble(ReadingToeicSession::getCompletionPercentage)
                    .average()
                    .orElse(0.0);

            double secondHalfAvg = recentSessions.stream()
                    .skip(midPoint)
                    .filter(session -> session.getCompletionPercentage() != null)
                    .mapToDouble(ReadingToeicSession::getCompletionPercentage)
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
            Optional<ReadingToeicSession> sessionOpt = getSessionById(sessionId);
            if (sessionOpt.isPresent() && sessionOpt.get().getUserId().equals(userId)) {
                readingSessionToeicRepository.deleteById(sessionId);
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
