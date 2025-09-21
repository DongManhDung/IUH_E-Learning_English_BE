package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.PracticingSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repository tối ưu cho PracticingSession sử dụng DynamoDB Enhanced Client
 * Bao gồm các query methods hiệu suất cao cho việc truy vấn dữ liệu
 */
@Repository
@RequiredArgsConstructor
public class PracticingSessionRepository {
    
    private final DynamoDbEnhancedClient enhancedClient;
    private static final String TABLE_NAME = "practicing_sessions";
    
    private DynamoDbTable<PracticingSession> getTable() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(PracticingSession.class));
    }
    
    /**
     * Lưu hoặc cập nhật practicing session
     */
    public PracticingSession save(PracticingSession session) {
        getTable().putItem(session);
        return session;
    }
    
    /**
     * Tìm session theo ID
     */
    public Optional<PracticingSession> findById(Long id) {
        PracticingSession session = getTable().getItem(Key.builder()
            .partitionValue(id)
            .build());
        return Optional.ofNullable(session);
    }
    
    /**
     * Tìm session theo userId và sessionId
     */
    public Optional<PracticingSession> findByUserIdAndSessionId(String userId, String sessionId) {
        Key key = Key.builder()
                .partitionValue(userId)
                .sortValue(sessionId)
                .build();
        return Optional.ofNullable(getTable().getItem(key));
    }
    
    /**
     * Tìm tất cả session của user
     */
    public List<PracticingSession> findByUserId(String userId) {
        Key partitionKey = Key.builder()
                .partitionValue(userId)
                .build();
        
        return getTable().query(QueryConditional.keyEqualTo(partitionKey))
                .items()
                .stream()
                .collect(Collectors.toList());
    }
    
    /**
     * Tìm session theo userId và activityType
     */
    public List<PracticingSession> findByUserIdAndActivityType(String userId, String activityType) {
        return findByUserId(userId).stream()
                .filter(session -> activityType.equals(session.getActivityType()))
                .collect(Collectors.toList());
    }
    
    /**
     * Tìm session theo userId trong khoảng thời gian
     */
    public List<PracticingSession> findByUserIdAndDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate) {
        return findByUserId(userId).stream()
                .filter(session -> session.getSessionDate() != null)
                .filter(session -> 
                    session.getSessionDate().isAfter(startDate) && 
                    session.getSessionDate().isBefore(endDate))
                .collect(Collectors.toList());
    }
    
    /**
     * Kiểm tra session có tồn tại không
     */
    public boolean existsById(Long id) {
        return findById(id).isPresent();
    }
    
    /**
     * Xóa session theo ID
     */
    public void deleteById(Long id) {
        getTable().deleteItem(Key.builder()
            .partitionValue(id)
            .build());
    }
}