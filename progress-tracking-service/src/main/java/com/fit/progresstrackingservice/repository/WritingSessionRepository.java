package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.ReadingToeicSession;
import com.fit.progresstrackingservice.entity.WritingSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.core.pagination.sync.SdkIterable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Repository cho WritingSession tối ưu hiệu suất với DynamoDB
 * Cung cấp các methods truy vấn và thống kê cho writing sessions
 */
@Repository
@RequiredArgsConstructor
public class WritingSessionRepository {
    
    private final DynamoDbEnhancedClient enhancedClient;
    private static final String TABLE_NAME = "WritingSession";
    
    private DynamoDbTable<WritingSession> getTable() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(WritingSession.class));
    }
    
    /**
     * Lưu hoặc cập nhật writing session
     */
    public WritingSession save(WritingSession session) {
        getTable().putItem(session);
        return session;
    }
    public List<WritingSession> getAllWritingSessions() {
        DynamoDbTable<WritingSession> table = enhancedClient.table(
                "WritingSession", TableSchema.fromBean(WritingSession.class));
        return table.scan().items().stream().collect(Collectors.toList());
    }
    
    /**
     * Tìm session theo ID
     */
    public Optional<WritingSession> findById(Long id) {
        WritingSession session = getTable().getItem(Key.builder()
            .partitionValue(id)
            .build());
        return Optional.ofNullable(session);
    }
    
    /**
     * Tìm tất cả sessions của một user sử dụng GSI
     */
    public List<WritingSession> findByUserId(String userId) {
       return getTable().scan()
               .items()
               .stream()
               .filter(se -> se.getUserId() != null && se.getUserId().equals(userId))
               .collect(Collectors.toList());
    }



    /**
     * Tìm sessions theo writingId
     */
    public List<WritingSession> findByUserIdAndWritingId(String userId, Long writingId) {
        return findByUserId(userId)
            .stream()
            .filter(session -> session.getWritingId() != null && session.getWritingId().equals(writingId))
            .collect(Collectors.toList());
    }
    public Optional<WritingSession> findIncompleteSessionByUserIdAndWritingId(String userId, Long writingId) {
        return findByUserId(userId).stream()
                .filter(session ->
                        Objects.equals(writingId, session.getWritingId())
                )
                .filter(session -> session.getEndTime() == null) // chỉ lấy session chưa hoàn thành
                .findFirst();// chỉ lấy 1 phần tử đầu tiên

    }
    public List<WritingSession> findByUserIdAndCompletedAtBetween(String userId, Long writingId, LocalDateTime start, LocalDateTime end) {
        return findByUserId(userId)
                .stream()
                .filter(session -> session.getWritingId() != null && session.getWritingId().equals(writingId))
                .filter(session -> session.getCompletedAt() != null)
                .filter(session -> !session.getCompletedAt().isBefore(start) 
                    && !session.getCompletedAt().isAfter(end))
                .collect(Collectors.toList());
    }

    
    /**
     * Tìm sessions hoàn thành trong khoảng thời gian
     */
    public List<WritingSession> findCompletedSessionsByDateRange(
            String userId, LocalDateTime startDate, LocalDateTime endDate) {

        return findByUserId(userId).stream()
                .filter(session -> Boolean.TRUE.equals(session.getIsCompleted())) // tránh NPE
                .filter(session -> {
                    LocalDateTime completedAt = session.getCompletedAt();
                    if (completedAt == null) return false;

                    // Nếu startDate hoặc endDate null thì bỏ qua điều kiện đó
                    boolean afterStart = (startDate == null) || !completedAt.isBefore(startDate);
                    boolean beforeEnd  = (endDate == null)   || !completedAt.isAfter(endDate);

                    return afterStart && beforeEnd;
                })
                .collect(Collectors.toList());
    }


    /**
     * Tìm sessions theo status
     */
    public List<WritingSession> findByUserIdAndStatus(String userId, String status) {
        return findByUserId(userId)
            .stream()
            .filter(session -> status.equals(session.getStatus()))
            .collect(Collectors.toList());
    }
    
    /**
     * Đếm số sessions hoàn thành
     */
    public long countCompletedSessionsByUserId(String userId) {
        return findByUserId(userId)
            .stream()
            .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
            .count();
    }
    
    /**
     * Tính điểm trung bình của user
     */
    public double getAverageScore(String userId) {
        List<WritingSession> completedSessions = findByUserId(userId)
            .stream()
            .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
            .filter(session -> session.getTotalScore() != null && session.getTotalScore() > 0)
            .collect(Collectors.toList());
        
        return completedSessions.isEmpty() ? 0.0 : 
            completedSessions.stream()
                .mapToDouble(WritingSession::getTotalScore)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Tính tổng thời gian viết của user
     */
    public long getTotalWritingTime(String userId) {
        return findByUserId(userId)
            .stream()
            .filter(session -> session.getTimeSpentSeconds() != null)
            .mapToLong(WritingSession::getTimeSpentSeconds)
            .sum();
    }
    
    /**
     * Lấy sessions gần đây nhất
     */
    public List<WritingSession> findRecentSessionsByUserId(String userId, int limit) {

        return findByUserId(userId)
            .stream()
            .sorted((a, b) -> {
                LocalDateTime timeA = a.getCompletedAt() != null ? a.getCompletedAt() : a.getStartTime();
                LocalDateTime timeB = b.getCompletedAt() != null ? b.getCompletedAt() : b.getStartTime();
                return timeB.compareTo(timeA);
            })
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    /**
     * Tính phần trăm completion trung bình
     */
    public double getAverageCompletionPercentage(String userId) {
        List<WritingSession> sessions = findByUserId(userId)
            .stream()
            .filter(session -> session.getCompletionPercentage() != null)
            .collect(Collectors.toList());
        
        return sessions.isEmpty() ? 0.0 : 
            sessions.stream()
                .mapToDouble(WritingSession::getCompletionPercentage)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Tìm sessions có điểm ngữ pháp cao nhất
     */
    public List<WritingSession> findTopGrammarSessions(String userId, int limit) {
        return findByUserId(userId)
            .stream()
            .filter(session -> session.getGrammaticalAccuracy() != null)
            .sorted((a, b) -> b.getGrammaticalAccuracy().compareTo(a.getGrammaticalAccuracy()))
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    /**
     * Xóa session theo ID
     */
    public void deleteById(Long id) {
        getTable().deleteItem(Key.builder()
            .partitionValue(id)
            .build());
    }
    
    /**
     * Kiểm tra session có tồn tại hay không
     */
    public boolean existsById(Long id) {
        return findById(id).isPresent();
    }
}