package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.SpeakingToeicSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class SpeakingSessionToeicRepository {
    private final DynamoDbEnhancedClient enhancedClient;
    private static final String TABLE_NAME = "SpeakingToeicSession";

    private DynamoDbTable<SpeakingToeicSession> getTable() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(SpeakingToeicSession.class));
    }
    public SpeakingToeicSession save(SpeakingToeicSession session) {
        getTable().putItem(session);
        return session;
    }
    public List<SpeakingToeicSession> getAllSpeakingSessions() {
        DynamoDbTable<SpeakingToeicSession> table = enhancedClient.table(
                "SpeakingToeicSession", TableSchema.fromBean(SpeakingToeicSession.class));
        return table.scan().items().stream().collect(Collectors.toList());
    }


    /**
     * Tìm session theo ID
     */
    public Optional<SpeakingToeicSession> findById(Long id) {
        SpeakingToeicSession session = getTable().getItem(Key.builder()
                .partitionValue(id)
                .build());
        return Optional.ofNullable(session);
    }
    public List<SpeakingToeicSession> findByUserId(String userId) {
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
        public List<SpeakingToeicSession> findByUserIdAndQuestionId(String userId, Long questionId) {
        return findByUserId(userId)
                .stream()
                .filter(session -> session.getQuestionId() != null && session.getQuestionId().equals(questionId))
                .collect(Collectors.toList());
    }
    public Optional<SpeakingToeicSession> findIncompleteSessionByUserIdAndQuestionId(String userId,Long questionId) {
        return findByUserId(userId).stream()
                .filter(session ->
                        Objects.equals(questionId, session.getQuestionId())
                )
                .filter(session -> session.getCompletedAt() == null) // chỉ lấy session chưa hoàn thành
                .findFirst();// chỉ lấy 1 phần tử đầu tiên

    }
    /**
     * Tìm sessions hoàn thành của user trong khoảng thời gian
     */
    public List<SpeakingToeicSession> findCompletedSessionsByUserIdAndDateRange(
            String userId, LocalDateTime startDate, LocalDateTime endDate) {
        return findByUserId(userId)
                .stream()
                .filter(session -> session.getCompletedAt() != null)
                .filter(session -> !session.getCompletedAt().isBefore(startDate)
                        && !session.getCompletedAt().isAfter(endDate))
                .collect(Collectors.toList());
    }

    /**
     * Tìm sessions theo status
     */
    public List<SpeakingToeicSession> findByUserIdAndStatus(String userId, String status) {
        return findByUserId(userId)
                .stream()
                .filter(session -> status.equals(session.getStatus()))
                .collect(Collectors.toList());
    }


    /**
     * Đếm số sessions hoàn thành của user
     */
    public long countCompletedSessionsByUserId(String userId) {
        return findByUserId(userId)
                .stream()
                .filter(session -> session.getCompletedAt() != null)
                .count();
    }

    public List<SpeakingToeicSession> findCompletedSessionsByDateRange(
            String userId, LocalDateTime startDate, LocalDateTime endDate) {
        return findByUserId(userId)
                .stream()
                .filter(session -> session.getCompletedAt() != null)
                .filter(session -> !session.getCompletedAt().isBefore(startDate)
                        && !session.getCompletedAt().isAfter(endDate))
                .collect(Collectors.toList());
    }
    public List<SpeakingToeicSession> findByUserIdAndCompletedAtBetween(String userId, LocalDateTime start, LocalDateTime end) {
        return findByUserId(userId)
                .stream()
                .filter(session -> session.getCompletedAt() != null)
                .filter(session -> !session.getCompletedAt().isBefore(start)
                        && !session.getCompletedAt().isAfter(end))
                .collect(Collectors.toList());
    }



    /**
     * Lấy sessions gần đây nhất của user
     */
    public List<SpeakingToeicSession> findRecentSessionsByUserId(String userId, int limit) {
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
