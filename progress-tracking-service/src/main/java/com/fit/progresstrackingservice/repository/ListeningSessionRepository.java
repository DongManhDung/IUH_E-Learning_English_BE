package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.ListeningSession;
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
 * Repository tối ưu cho ListeningSession sử dụng DynamoDB Enhanced Client
 * Bao gồm các query methods hiệu suất cao cho việc truy vấn dữ liệu
 */
@Repository
@RequiredArgsConstructor
public class ListeningSessionRepository {
    
    private final DynamoDbEnhancedClient enhancedClient;
    private static final String TABLE_NAME = "ListeningSession";
    
    private DynamoDbTable<ListeningSession> getTable() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(ListeningSession.class));
    }
    
    /**
     * Lưu hoặc cập nhật listening session
     */
    public ListeningSession save(ListeningSession session) {
        getTable().putItem(session);
        return session;
    }
    
    /**
     * Tìm session theo ID
     */
    public Optional<ListeningSession> findById(Long id) {
        ListeningSession session = getTable().getItem(Key.builder()
            .partitionValue(id)
            .build());
        return Optional.ofNullable(session);
    }
    

    
    /**
     * Tìm tất cả session của user
     */
    public List<ListeningSession> findByUserId(String userId) {
        return getTable().scan()
                .items()
                .stream()
                .filter(se->se.getUserId()!=null && se.getUserId().equals(userId))
                .collect(Collectors.toList());
    }
    
    /**
     * Tìm session theo userId và testId
     */
    public List<ListeningSession> findByUserIdAndTestId(String userId, Long testId) {
        return findByUserId(userId).stream()
                .filter(session -> testId.equals(session.getTestId()))
                .collect(Collectors.toList());
    }
    
    /**
     * Tìm session theo userId trong khoảng thời gian
     */
    public List<ListeningSession> findByUserIdAndDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate) {
        return findByUserId(userId).stream()
                .filter(session -> session.getCompletedAt() != null)
                .filter(session -> 
                    session.getCompletedAt().isAfter(startDate) &&
                    session.getCompletedAt().isBefore(endDate))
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