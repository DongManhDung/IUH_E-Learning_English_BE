package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.entity.ListeningSession;
import com.fit.progresstrackingservice.entity.PracticingSession;
import com.fit.progresstrackingservice.entity.ReadingSession;
import com.fit.progresstrackingservice.service.ProgressSummary;
import com.fit.progresstrackingservice.service.ProgressTrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ProgressController {

    private final ProgressTrackingService progressService;

    // Reading Progress Endpoints
    @GetMapping("/reading/user/{userId}")
    public ResponseEntity<List<ReadingSession>> getUserReadingProgress(@PathVariable String userId) {
        try {
            List<ReadingSession> progress = progressService.getUserReadingProgress(userId);
            return ResponseEntity.ok(progress);
        } catch (Exception e) {
            log.error("Error getting reading progress for user: {}", userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/reading/user/{userId}/session/{sessionId}")
    public ResponseEntity<ReadingSession> getReadingSession(
            @PathVariable String userId, 
            @PathVariable String sessionId) {
        try {
            Optional<ReadingSession> session = progressService.getReadingSession(userId, sessionId);
            return session.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("Error getting reading session: {} for user: {}", sessionId, userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/reading/user/{userId}/test/{testId}")
    public ResponseEntity<List<ReadingSession>> getReadingProgressByTest(
            @PathVariable String userId, 
            @PathVariable String testId) {
        try {
            List<ReadingSession> progress = progressService.getReadingProgressByTest(userId, testId);
            return ResponseEntity.ok(progress);
        } catch (Exception e) {
            log.error("Error getting reading progress for test: {} and user: {}", testId, userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // Listening Progress Endpoints
    @GetMapping("/listening/user/{userId}")
    public ResponseEntity<List<ListeningSession>> getUserListeningProgress(@PathVariable String userId) {
        try {
            List<ListeningSession> progress = progressService.getUserListeningProgress(userId);
            return ResponseEntity.ok(progress);
        } catch (Exception e) {
            log.error("Error getting listening progress for user: {}", userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/listening/user/{userId}/session/{sessionId}")
    public ResponseEntity<ListeningSession> getListeningSession(
            @PathVariable String userId, 
            @PathVariable String sessionId) {
        try {
            Optional<ListeningSession> session = progressService.getListeningSession(userId, sessionId);
            return session.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("Error getting listening session: {} for user: {}", sessionId, userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/listening/user/{userId}/test/{testId}")
    public ResponseEntity<List<ListeningSession>> getListeningProgressByTest(
            @PathVariable String userId, 
            @PathVariable String testId) {
        try {
            List<ListeningSession> progress = progressService.getListeningProgressByTest(userId, testId);
            return ResponseEntity.ok(progress);
        } catch (Exception e) {
            log.error("Error getting listening progress for test: {} and user: {}", testId, userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // Practicing Progress Endpoints
    @GetMapping("/practicing/user/{userId}")
    public ResponseEntity<List<PracticingSession>> getUserPracticingProgress(@PathVariable String userId) {
        try {
            List<PracticingSession> progress = progressService.getUserPracticingProgress(userId);
            return ResponseEntity.ok(progress);
        } catch (Exception e) {
            log.error("Error getting practicing progress for user: {}", userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/practicing/user/{userId}/session/{sessionId}")
    public ResponseEntity<PracticingSession> getPracticingSession(
            @PathVariable String userId, 
            @PathVariable String sessionId) {
        try {
            Optional<PracticingSession> session = progressService.getPracticingSession(userId, sessionId);
            return session.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("Error getting practicing session: {} for user: {}", sessionId, userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/practicing/user/{userId}/activity/{activityType}")
    public ResponseEntity<List<PracticingSession>> getPracticingProgressByActivity(
            @PathVariable String userId, 
            @PathVariable String activityType) {
        try {
            List<PracticingSession> progress = progressService.getPracticingProgressByActivity(userId, activityType);
            return ResponseEntity.ok(progress);
        } catch (Exception e) {
            log.error("Error getting practicing progress for activity: {} and user: {}", activityType, userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // Summary Endpoint
    @GetMapping("/summary/user/{userId}")
    public ResponseEntity<ProgressSummary> getUserProgressSummary(@PathVariable String userId) {
        try {
            ProgressSummary summary = progressService.getUserProgressSummary(userId);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            log.error("Error getting progress summary for user: {}", userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Progress Tracking Service is running");
    }
}