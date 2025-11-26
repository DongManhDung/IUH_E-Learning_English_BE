package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.ReadingToeicSession;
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
public class ReadingSessionToeicRepository {
    private final DynamoDbEnhancedClient enhancedClient;
    private static final String TABLE_NAME = "ReadingToeicSession";

    private DynamoDbTable<ReadingToeicSession> getTable() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(ReadingToeicSession.class));
    }
    /**
     * Lưu hoặc cập nhật reading session
     */
    public ReadingToeicSession save(ReadingToeicSession session) {
        getTable().putItem(session);
        return session;
    }
    public List<ReadingToeicSession> getAllReadingSessions() {
        DynamoDbTable<ReadingToeicSession> table = enhancedClient.table(
                "ReadingToeicSession", TableSchema.fromBean(ReadingToeicSession.class));
        return table.scan().items().stream().collect(Collectors.toList());
    }

    /**
     * Tìm session theo ID
     */
    public Optional<ReadingToeicSession> findById(Long id) {
        ReadingToeicSession session = getTable().getItem(Key.builder()
                .partitionValue(id)
                .build());
        return Optional.ofNullable(session);
    }
    public List<ReadingToeicSession> findByUserId(String userId) {
        return getTable().scan()
                .items()
                .stream()
                .filter(session -> Objects.equals(session.getUserId(), userId))
                .collect(Collectors.toList());
    }


    /**
     * Tìm session theo userId và testId
     */
    public List<ReadingToeicSession> findByUserIdAndItemIdAndSectionId(String userId, Long itemId, Long sectionId) {
        return findByUserId(userId).stream()
                .filter(session ->
                        Objects.equals(itemId, session.getItemId()) &&
                                Objects.equals(sectionId, session.getSectionId())
                )
                .collect(Collectors.toList());
    }
    public Optional<ReadingToeicSession> findIncompleteSessionByUserIdAndItemIdAndSectionId(String userId, Long itemId,Long sectionId) {
        return findByUserId(userId).stream()
                .filter(session ->
                        Objects.equals(itemId, session.getItemId()) &&
                                Objects.equals(sectionId, session.getSectionId())
                )
                .filter(session -> session.getEndTime() == null) // chỉ lấy session chưa hoàn thành
                .findFirst();// chỉ lấy 1 phần tử đầu tiên

    }
    /**
     * Tìm session theo userId trong khoảng thời gian
     */
    public List<ReadingToeicSession> findByUserIdAndDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate) {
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



}
