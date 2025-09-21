package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.PracticingSessionDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.PracticingSession;
import com.fit.progresstrackingservice.service.PracticingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller quản lý Practicing Session - Tiến độ luyện tập (Grammar, Vocabulary, Quiz)
 * Cung cấp các API để theo dõi và quản lý phiên luyện tập của user
 */
@Slf4j
@RestController
@RequestMapping("/api/practicing")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PracticingController {
    
    private final PracticingSessionService practicingSessionService;
    
    /**
     * Tạo session luyện tập mới
     */
    @PostMapping("/sessions")
    public ResponseEntity<ApiResponse<PracticingSession>> createSession(
            @Valid @RequestBody PracticingSessionDTO sessionDTO) {
        try {
            log.info("Tạo practicing session mới cho user: {}, activityId: {}, type: {}", 
                sessionDTO.getUserId(), sessionDTO.getActivityId(), sessionDTO.getActivityType());
            
            PracticingSession session = practicingSessionService.createSession(sessionDTO);
            
            return ResponseEntity.ok(
                ApiResponse.<PracticingSession>builder()
                    .success(true)
                    .message("Tạo practicing session thành công")
                    .data(session)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi tạo practicing session: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<PracticingSession>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Cập nhật kết quả practicing session
     */
    @PutMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<PracticingSession>> updateSession(
            @PathVariable Long sessionId,
            @Valid @RequestBody PracticingSessionDTO sessionDTO) {
        try {
            log.info("Cập nhật practicing session: {}", sessionId);
            
            PracticingSession updatedSession = practicingSessionService.updateSession(sessionId, sessionDTO);
            
            return ResponseEntity.ok(
                ApiResponse.<PracticingSession>builder()
                    .success(true)
                    .message("Cập nhật practicing session thành công")
                    .data(updatedSession)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật practicing session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<PracticingSession>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thông tin chi tiết một practicing session
     */
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<PracticingSession>> getSession(@PathVariable Long sessionId) {
        try {
            log.info("Lấy thông tin practicing session: {}", sessionId);
            
            return practicingSessionService.getSessionById(sessionId)
                .map(session -> ResponseEntity.ok(
                    ApiResponse.<PracticingSession>builder()
                        .success(true)
                        .message("Lấy thông tin practicing session thành công")
                        .data(session)
                        .timestamp(LocalDateTime.now())
                        .build()))
                .orElse(ResponseEntity.notFound().build());
                
        } catch (Exception e) {
            log.error("Lỗi khi lấy practicing session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<PracticingSession>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy tất cả practicing session của user
     */
    @GetMapping("/users/{userId}/sessions")
    public ResponseEntity<ApiResponse<List<PracticingSession>>> getUserSessions(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            log.info("Lấy danh sách practicing sessions của user: {} (page: {}, size: {})", 
                userId, page, size);
            
            List<PracticingSession> sessions = practicingSessionService.getSessionsByUserId(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<PracticingSession>>builder()
                    .success(true)
                    .message("Lấy danh sách practicing sessions thành công")
                    .data(sessions)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy practicing sessions của user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<PracticingSession>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy sessions theo activity type (GRAMMAR, VOCABULARY, QUIZ)
     */
    @GetMapping("/users/{userId}/sessions/type/{activityType}")
    public ResponseEntity<ApiResponse<List<PracticingSession>>> getSessionsByActivityType(
            @PathVariable String userId,
            @PathVariable String activityType) {
        try {
            log.info("Lấy sessions theo activity type {} cho user: {}", activityType, userId);
            
            List<PracticingSession> sessions = practicingSessionService.getSessionsByUserIdAndActivityType(userId, activityType);
            
            return ResponseEntity.ok(
                ApiResponse.<List<PracticingSession>>builder()
                    .success(true)
                    .message("Lấy sessions theo activity type thành công")
                    .data(sessions)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy sessions theo activity type {} cho user {}: {}", activityType, userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<PracticingSession>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy sessions theo activityId (cùng một bài grammar/vocabulary/quiz)
     */
    @GetMapping("/activities/{activityId}/sessions")
    public ResponseEntity<ApiResponse<List<PracticingSession>>> getSessionsByActivityId(
            @PathVariable Long activityId) {
        try {
            log.info("Lấy danh sách sessions cho activity: {}", activityId);
            
            List<PracticingSession> sessions = practicingSessionService.getSessionsByActivityId(activityId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<PracticingSession>>builder()
                    .success(true)
                    .message("Lấy danh sách sessions theo activity thành công")
                    .data(sessions)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy sessions theo activityId {}: {}", activityId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<PracticingSession>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Hoàn thành practicing session với score
     */
    @PutMapping("/sessions/{sessionId}/complete")
    public ResponseEntity<ApiResponse<PracticingSession>> completeSession(
            @PathVariable Long sessionId,
            @RequestBody PracticingSessionDTO completionData) {
        try {
            log.info("Hoàn thành practicing session: {} với score: {}", 
                sessionId, completionData.getScore());
            
            PracticingSession completedSession = practicingSessionService.completeSession(sessionId, completionData);
            
            return ResponseEntity.ok(
                ApiResponse.<PracticingSession>builder()
                    .success(true)
                    .message("Hoàn thành practicing session thành công")
                    .data(completedSession)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi hoàn thành practicing session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<PracticingSession>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thống kê practicing của user
     */
    @GetMapping("/users/{userId}/stats")
    public ResponseEntity<ApiResponse<Object>> getUserPracticingStats(@PathVariable String userId) {
        try {
            log.info("Lấy thống kê practicing cho user: {}", userId);
            
            var stats = practicingSessionService.getUserStats(userId);
            
            return ResponseEntity.ok(
                ApiResponse.builder()
                    .success(true)
                    .message("Lấy thống kê practicing thành công")
                    .data(stats)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê practicing cho user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thống kê theo activity type
     */
    @GetMapping("/users/{userId}/stats/{activityType}")
    public ResponseEntity<ApiResponse<Object>> getUserStatsByActivityType(
            @PathVariable String userId,
            @PathVariable String activityType) {
        try {
            log.info("Lấy thống kê {} cho user: {}", activityType, userId);
            
            var stats = practicingSessionService.getUserStatsByActivityType(userId, activityType);
            
            return ResponseEntity.ok(
                ApiResponse.builder()
                    .success(true)
                    .message("Lấy thống kê " + activityType + " thành công")
                    .data(stats)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê {} cho user {}: {}", activityType, userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy leaderboard theo activity type
     */
    @GetMapping("/leaderboard/{activityType}")
    public ResponseEntity<ApiResponse<List<Object>>> getLeaderboardByActivityType(
            @PathVariable String activityType,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            log.info("Lấy leaderboard {} (top {})", activityType, limit);
            
            var leaderboard = practicingSessionService.getLeaderboardByActivityType(activityType, limit);
            
            return ResponseEntity.ok(
                ApiResponse.<List<Object>>builder()
                    .success(true)
                    .message("Lấy leaderboard thành công")
                    .data(leaderboard)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy leaderboard {}: {}", activityType, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<Object>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Xóa practicing session
     */
    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> deleteSession(@PathVariable Long sessionId) {
        try {
            log.info("Xóa practicing session: {}", sessionId);
            
            practicingSessionService.deleteSession(sessionId);
            
            return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                    .success(true)
                    .message("Xóa practicing session thành công")
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi xóa practicing session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<Void>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
}