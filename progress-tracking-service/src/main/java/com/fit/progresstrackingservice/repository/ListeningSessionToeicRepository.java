package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.ListeningToeicSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class ListeningSessionToeicRepository {
    private final DynamoDbEnhancedClient enhancedClient;
    private static final String TABLE_NAME = "ListeningToeicSession";
    private DynamoDbTable<ListeningToeicSession> getTable() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(ListeningToeicSession.class));
    }
    public ListeningToeicSession save(ListeningToeicSession session) {
        getTable().putItem(session);
        return session;
    }
    public List<ListeningToeicSession> getAllListeningSessions() {
        DynamoDbTable<ListeningToeicSession> table = enhancedClient.table(
                "ListeningToeicSession", TableSchema.fromBean(ListeningToeicSession.class));
        return table.scan().items().stream().collect(Collectors.toList());
    }
    public Optional<ListeningToeicSession> findById(Long id) {
        ListeningToeicSession session = getTable().getItem(Key.builder()
                .partitionValue(id)
                .build());
        return Optional.ofNullable(session);
    }
    /**
     * Tìm tất cả session của user
     */
    public List<ListeningToeicSession> findByUserId(String userId) {
        return getTable().scan()
                .items()
                .stream()
                .filter(se->se.getUserId()!=null && se.getUserId().equals(userId))
                .collect(Collectors.toList());
    }
    public List<ListeningToeicSession> findByUserIdAndPartName(String userId, String partName) {
        return findByUserId(userId).stream()
                .filter(session -> partName.equals(session.getPartName()))
                .collect(Collectors.toList());
    }
    public Optional<ListeningToeicSession> findIncompleteSessionByUserIdAndPartName(String userId, String partName) {
        return findByUserId(userId).stream()
                .filter(session -> partName.equals(session.getPartName()))
                .filter(session -> session.getCompletedAt() == null) // chỉ lấy session chưa hoàn thành
                .findFirst();// chỉ lấy 1 phần tử đầu tiên

    }

    public List<ListeningToeicSession> findByUserIdAndDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate) {
        return findByUserId(userId).stream()
                .filter(session -> session.getCompletedAt() != null)
                .filter(session ->
                        session.getCompletedAt().isAfter(startDate) &&
                                session.getCompletedAt().isBefore(endDate))
                .collect(Collectors.toList());
    }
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
