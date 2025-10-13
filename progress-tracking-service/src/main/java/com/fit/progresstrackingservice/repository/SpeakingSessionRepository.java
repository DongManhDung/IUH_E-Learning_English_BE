package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.SpeakingSession;
import com.fit.progresstrackingservice.entity.WritingSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repository tối ưu cho SpeakingSession sử dụng DynamoDB Enhanced Client
 * Bao gồm các query methods hiệu suất cao cho việc truy vấn dữ liệu
 */
@Repository
@RequiredArgsConstructor
public class SpeakingSessionRepository {
    
    private final DynamoDbEnhancedClient enhancedClient;
    private static final String TABLE_NAME = "SpeakingSession";
    
    private DynamoDbTable<SpeakingSession> getTable() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(SpeakingSession.class));
    }
    
    /**
     * Lưu hoặc cập nhật speaking session
     */
    public SpeakingSession save(SpeakingSession session) {
        getTable().putItem(session);
        return session;
    }
    
    /**
     * Tìm session theo ID
     */
    public Optional<SpeakingSession> findById(Long id) {
        SpeakingSession session = getTable().getItem(Key.builder()
            .partitionValue(id)
            .build());
        return Optional.ofNullable(session);
    }
    

    public List<SpeakingSession> findByUserId(String userId) {
        return getTable()
                .scan()
                .items()
                .stream()
                .filter(se -> se.getUserId() != null && se.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    
    /**
     * Tìm sessions của user theo topicId
     */
    public List<SpeakingSession> findByUserIdAndTopicId(String userId, Long topicId) {
        return findByUserId(userId)
            .stream()
            .filter(session -> session.getTopicId() != null && session.getTopicId().equals(topicId))
            .collect(Collectors.toList());
    }
    
    /**
     * Tìm sessions hoàn thành của user trong khoảng thời gian
     */
    public List<SpeakingSession> findCompletedSessionsByUserIdAndDateRange(
            String userId, LocalDateTime startDate, LocalDateTime endDate) {
        return findByUserId(userId)
            .stream()
            .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
            .filter(session -> session.getCompletedAt() != null)
            .filter(session -> !session.getCompletedAt().isBefore(startDate) 
                && !session.getCompletedAt().isAfter(endDate))
            .collect(Collectors.toList());
    }
    
    /**
     * Tìm sessions theo status
     */
    public List<SpeakingSession> findByUserIdAndStatus(String userId, String status) {
        return findByUserId(userId)
            .stream()
            .filter(session -> status.equals(session.getStatus()))
            .collect(Collectors.toList());
    }
    
    /**
     * Tìm sessions theo difficulty level
     */
    public List<SpeakingSession> findByUserIdAndDifficulty(String userId, String difficulty) {
        return findByUserId(userId)
            .stream()
            .filter(session -> difficulty.equals(session.getDifficulty()))
            .collect(Collectors.toList());
    }
    
    /**
     * Đếm số sessions hoàn thành của user
     */
    public long countCompletedSessionsByUserId(String userId) {
        return findByUserId(userId)
            .stream()
            .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
            .count();
    }

    public List<SpeakingSession> findCompletedSessionsByDateRange(
            String userId, LocalDateTime startDate, LocalDateTime endDate) {
        return findByUserId(userId)
                .stream()
                .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
                .filter(session -> session.getCompletedAt() != null)
                .filter(session -> !session.getCompletedAt().isBefore(startDate)
                        && !session.getCompletedAt().isAfter(endDate))
                .collect(Collectors.toList());
    }
    public List<SpeakingSession> findByUserIdAndCompletedAtBetween(String userId, LocalDateTime start, LocalDateTime end) {
        return findByUserId(userId)
                .stream()
                .filter(session -> session.getCompletedAt() != null)
                .filter(session -> !session.getCompletedAt().isBefore(start)
                        && !session.getCompletedAt().isAfter(end))
                .collect(Collectors.toList());
    }

    /**
     * Tính điểm pronunciation trung bình của user
     */
    public double getAveragePronunciationScore(String userId) {
        List<SpeakingSession> completedSessions = findByUserId(userId)
            .stream()
            .filter(session -> session.getIsCompleted() != null && session.getIsCompleted())
            .filter(session -> session.getPronunciationScore() > 0)
            .collect(Collectors.toList());
        
        return completedSessions.isEmpty() ? 0.0 : 
            completedSessions.stream()
                .mapToDouble(SpeakingSession::getPronunciationScore)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Lấy sessions gần đây nhất của user
     */
    public List<SpeakingSession> findRecentSessionsByUserId(String userId, int limit) {
        return findByUserId(userId)
            .stream()
            .sorted((a, b) -> {
                LocalDateTime timeA = a.getCompletedAt() != null ? a.getCompletedAt() : a.getStartTime();
                LocalDateTime timeB = b.getCompletedAt() != null ? b.getCompletedAt() : b.getStartTime();
                return timeB.compareTo(timeA); // Sắp xếp giảm dần theo thời gian
            })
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