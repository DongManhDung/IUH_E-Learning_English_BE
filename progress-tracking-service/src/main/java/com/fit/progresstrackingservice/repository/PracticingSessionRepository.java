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
    private static final String TABLE_NAME = "PracticingSession";
    
    private DynamoDbTable<PracticingSession> getTable() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(PracticingSession.class));
    }
    public List<PracticingSession> getAllPracticingSessions() {
        DynamoDbTable<PracticingSession> table = enhancedClient.table(
                "PracticingSession", TableSchema.fromBean(PracticingSession.class));
        return table.scan().items().stream().collect(Collectors.toList());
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
    public List<PracticingSession> findByUserIdAndSessionId(String userId, Long activityId) {
      return getTable().scan()
              .items()
              .stream()
              .filter(se->se.getUserId().equals(userId)&& se.getActivityId().equals(activityId))
              .collect(Collectors.toList());
    }
    
    /**
     * Tìm tất cả session của user
     */
    public List<PracticingSession> findByUserId(String userId) {
        return getTable().scan()
                .items()
                .stream()
                .filter(se->se.getUserId()!=null && se.getUserId().equals(userId))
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
                .filter(session -> session.getEndTime() != null)
                .filter(session -> 
                    session.getEndTime().isAfter(startDate) &&
                    session.getEndTime().isBefore(endDate))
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
    
    /**
     * Xóa session theo entity object
     */
    public void delete(PracticingSession session) {
        if (session != null && session.getId() != null) {
            deleteById(session.getId());
        }
    }
}