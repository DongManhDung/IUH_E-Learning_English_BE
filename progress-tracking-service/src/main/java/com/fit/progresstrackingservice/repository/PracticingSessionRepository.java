package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.PracticingSession;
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
public class PracticingSessionRepository {
    
    private final DynamoDbTable<PracticingSession> table;
    
    public PracticingSessionRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient) {
        this.table = dynamoDbEnhancedClient.table("PracticingSession", TableSchema.fromBean(PracticingSession.class));
    }
    
    public void save(PracticingSession session) {
        table.putItem(session);
    }
    
    public Optional<PracticingSession> findByUserIdAndSessionId(String userId, String sessionId) {
        Key key = Key.builder()
                .partitionValue(userId)
                .sortValue(sessionId)
                .build();
        return Optional.ofNullable(table.getItem(key));
    }
    
    public List<PracticingSession> findByUserId(String userId) {
        Key partitionKey = Key.builder()
                .partitionValue(userId)
                .build();
        
        return table.query(QueryConditional.keyEqualTo(partitionKey))
                .items()
                .stream()
                .collect(Collectors.toList());
    }
    
    public List<PracticingSession> findByUserIdAndActivityType(String userId, String activityType) {
        return findByUserId(userId).stream()
                .filter(session -> activityType.equals(session.getActivityType()))
                .collect(Collectors.toList());
    }
}