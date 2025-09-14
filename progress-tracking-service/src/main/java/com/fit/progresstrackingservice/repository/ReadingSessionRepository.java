package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.ReadingSession;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class ReadingSessionRepository {
    
    private final DynamoDbTable<ReadingSession> table;
    
    public ReadingSessionRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient) {
        this.table = dynamoDbEnhancedClient.table("ReadingSession", TableSchema.fromBean(ReadingSession.class));
    }
    
    public void save(ReadingSession session) {
        table.putItem(session);
    }
    
    public Optional<ReadingSession> findByUserIdAndSessionId(String userId, String sessionId) {
        Key key = Key.builder()
                .partitionValue(userId)
                .sortValue(sessionId)
                .build();
        return Optional.ofNullable(table.getItem(key));
    }
    
    public List<ReadingSession> findByUserId(String userId) {
        Key partitionKey = Key.builder()
                .partitionValue(userId)
                .build();
        
        return table.query(QueryConditional.keyEqualTo(partitionKey))
                .items()
                .stream()
                .collect(Collectors.toList());
    }
    
    public List<ReadingSession> findByUserIdAndTestId(String userId, String testId) {
        return findByUserId(userId).stream()
                .filter(session -> testId.equals(session.getTestId()))
                .collect(Collectors.toList());
    }
}