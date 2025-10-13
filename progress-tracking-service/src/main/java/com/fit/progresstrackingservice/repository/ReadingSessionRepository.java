package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.ReadingSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Repository tối ưu cho ReadingSession sử dụng DynamoDB Enhanced Client
 * Bao gồm các query methods hiệu suất cao cho việc truy vấn dữ liệu
 */
@Repository
@RequiredArgsConstructor
public class ReadingSessionRepository {
    
    private final DynamoDbEnhancedClient enhancedClient;
    private static final String TABLE_NAME = "ReadingSession";
    
    private DynamoDbTable<ReadingSession> getTable() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(ReadingSession.class));
    }
    
    /**
     * Lưu hoặc cập nhật reading session
     */
    public ReadingSession save(ReadingSession session) {
        getTable().putItem(session);
        return session;
    }
    
    /**
     * Tìm session theo ID
     */
    public Optional<ReadingSession> findById(Long id) {
        ReadingSession session = getTable().getItem(Key.builder()
            .partitionValue(id)
            .build());
        return Optional.ofNullable(session);
    }
    

    
    /**
     * Tìm tất cả session của user
     */
    public List<ReadingSession> findByUserId(String userId) {
        return getTable().scan()
                .items()
                .stream()
                .filter(session -> Objects.equals(session.getUserId(), userId))
                .collect(Collectors.toList());
    }


    /**
     * Tìm session theo userId và testId
     */
    public List<ReadingSession> findByUserIdAndTestId(String userId, Long testId) {
        return findByUserId(userId).stream()
                .filter(session -> testId.equals(session.getTestId()))
                .collect(Collectors.toList());
    }
    
    /**
     * Tìm session theo userId trong khoảng thời gian
     */
    public List<ReadingSession> findByUserIdAndDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate) {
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