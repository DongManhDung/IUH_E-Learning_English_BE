package com.fit.progresstrackingservice.init;


import com.fit.progresstrackingservice.entity.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.CreateTableEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ResourceInUseException;

@Component
public class DynamoDBInitializer implements CommandLineRunner {
    private final DynamoDbEnhancedClient enhancedClient;

    public  DynamoDBInitializer(DynamoDbEnhancedClient enhancedClient) {
        this.enhancedClient = enhancedClient;
    }

    @Override
    public void run(String... args) throws Exception {
       createTableIfNotExists(UserProgress.class,"UserProgress");
       createTableIfNotExists(ListeningSession.class,"ListeningSession");
       createTableIfNotExists(SpeakingSession.class,"SpeakingSession");
       createTableIfNotExists(WritingSession.class,"WritingSession");
       createTableIfNotExists(PracticingSession.class,"PracticingSession");
       createTableIfNotExists(ExerciseResult.class,"ExerciseResult");
       createTableIfNotExists(ExerciseResult.class,"Feedback");
       createTableIfNotExists(DailyGoal.class,"DailyGoal");
       createTableIfNotExists(ReadingSession.class,"ReadingSession");
       createTableIfNotExists(AIConversation.class,"AIConversation");
       createTableIfNotExists(Answer.class,"Answer");

    }
    private <T> void createTableIfNotExists(Class<T> clazz, String tableName) {
        try{
            enhancedClient.table(tableName, TableSchema.fromBean(clazz))
                    .createTable(CreateTableEnhancedRequest.builder().build());
            System.out.println("Table '" + tableName + "' created.");
        } catch (ResourceInUseException e) {
            System.out.println("Table '" + tableName + "' already exists.");
        } catch (Exception e) {
            System.err.println("Failed to create table '" + tableName + "': " + e.getMessage());
        }

    }
}
