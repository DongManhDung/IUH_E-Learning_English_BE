package com.fit.progresstrackingservice.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
@Slf4j
public class UserProgressListener {

    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = "user.progress.queue")
    public void handleUserProgressMessage(String messageJson) {
        try {
            log.info("Received user progress message: {}", messageJson);
            
            // Parse JSON message
            Map<String, Object> messageData = objectMapper.readValue(messageJson, Map.class);
            
            // Extract fields
            String userId = (String) messageData.get("userId");
            String action = (String) messageData.get("action");
            String timestamp = (String) messageData.get("timestamp");
            String sessionId = (String) messageData.get("sessionId");
            String ipAddress = (String) messageData.get("ipAddress");
            String userAgent = (String) messageData.get("userAgent");
            String deviceType = (String) messageData.get("deviceType");
            String platform = (String) messageData.get("platform");
            
            // Log user activity
            log.info("User Activity - UserId: {}, Action: {}, SessionId: {}, Timestamp: {}", 
                    userId, action, sessionId, timestamp);
            log.info("Device Info - IP: {}, Device: {}, Platform: {}, UserAgent: {}", 
                    ipAddress, deviceType, platform, userAgent);
            
            // Process the user activity
            processUserActivity(userId, action, timestamp, sessionId, ipAddress, 
                              userAgent, deviceType, platform);
            
        } catch (JsonProcessingException e) {
            log.error("Failed to parse user progress message: {}", messageJson, e);
        } catch (Exception e) {
            log.error("Error processing user progress message", e);
        }
    }
    
    private void processUserActivity(String userId, String action, String timestamp, 
                                   String sessionId, String ipAddress, String userAgent,
                                   String deviceType, String platform) {
        try {
            // Parse timestamp
            LocalDateTime activityTime = LocalDateTime.parse(timestamp, 
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS"));
            
            // Process based on action type
            switch (action.toUpperCase()) {
                case "LOGIN":
                    handleUserLogin(userId, sessionId, activityTime, ipAddress, 
                                  userAgent, deviceType, platform);
                    break;
                case "LOGOUT":
                    handleUserLogout(userId, sessionId, activityTime, ipAddress, 
                                   userAgent, deviceType, platform);
                    break;
                default:
                    log.warn("Unknown user action: {}", action);
            }
            
        } catch (Exception e) {
            log.error("Failed to process user activity for userId: {}", userId, e);
        }
    }
    
    private void handleUserLogin(String userId, String sessionId, LocalDateTime loginTime,
                               String ipAddress, String userAgent, String deviceType, 
                               String platform) {
        log.info("Processing LOGIN for userId: {} at {}", userId, loginTime);
        
        // TODO: Implement actual login tracking logic
        // - Create or update user session record
        // - Track login statistics
        // - Update user activity metrics
        // - Store device and location information
        
        // Example: Save to database or update cache
        // userActivityService.recordLogin(userId, sessionId, loginTime, ipAddress, deviceType, platform);
    }
    
    private void handleUserLogout(String userId, String sessionId, LocalDateTime logoutTime,
                                String ipAddress, String userAgent, String deviceType, 
                                String platform) {
        log.info("Processing LOGOUT for userId: {} at {}", userId, logoutTime);
        
        // TODO: Implement actual logout tracking logic
        // - End user session record
        // - Calculate session duration
        // - Update user activity metrics
        // - Clean up temporary data
        
        // Example: Save to database or update cache
        // userActivityService.recordLogout(userId, sessionId, logoutTime);
    }
}