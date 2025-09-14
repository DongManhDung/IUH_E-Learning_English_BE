package com.fit.progresstrackingservice.repository;

import com.fit.progresstrackingservice.entity.ListeningSession;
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
public class ListeningSessionRepository {
    
    private final DynamoDbTable<ListeningSession> table;
    
    public ListeningSessionRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient) {
        this.table = dynamoDbEnhancedClient.table("ListeningSession", TableSchema.fromBean(ListeningSession.class));
    }
    
    public void save(ListeningSession session) {
        table.putItem(session);
    }
    
    public Optional<ListeningSession> findByUserIdAndSessionId(String userId, String sessionId) {
        Key key = Key.builder()
                .partitionValue(userId)
                .sortValue(sessionId)
                .build();
        return Optional.ofNullable(table.getItem(key));
    }
    
    public List<ListeningSession> findByUserId(String userId) {
        Key partitionKey = Key.builder()
                .partitionValue(userId)
                .build();
        
        return table.query(QueryConditional.keyEqualTo(partitionKey))
                .items()
                .stream()
                .collect(Collectors.toList());
    }
    
    public List<ListeningSession> findByUserIdAndTestId(String userId, String testId) {
        return findByUserId(userId).stream()
                .filter(session -> testId.equals(session.getTestId()))
                .collect(Collectors.toList());
    }
}