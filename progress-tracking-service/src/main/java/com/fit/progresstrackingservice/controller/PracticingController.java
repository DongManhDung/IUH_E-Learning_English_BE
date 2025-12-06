package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.PracticingSession;
import com.fit.progresstrackingservice.repository.PracticingSessionRepository;
import com.fit.progresstrackingservice.service.PracticingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller quản lý Practicing Session - Tiến độ luyện tập (Grammar, Vocabulary, Quiz)
 * Cung cấp các API để theo dõi và quản lý phiên luyện tập của user
 */
@Slf4j
@RestController
@RequestMapping("progress-tracking-service/api/practicing")
@RequiredArgsConstructor
public class PracticingController {
    
    private final PracticingSessionService practicingSessionService;
    private final PracticingSessionRepository practicingSessionRepository;
    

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
            
            List<PracticingSession> sessions = practicingSessionRepository.findByUserIdAndActivityType(userId, activityType);
            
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
     * Lấy practing sessions trong khoảng thời gian
     */
    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<ApiResponse<List<PracticingSession>>> getSessionsByDateRange(
            @PathVariable String userId,
            @RequestParam(defaultValue = "10") int limit) {

        try {
            List<PracticingSession> sessions = practicingSessionService.getSessionsByUserAndDaterecent(userId, limit);



            return ResponseEntity.ok(ApiResponse.success(sessions,
                    "Lấy listening sessions theo thời gian thành công"));

        } catch (Exception e) {
            log.error("Lỗi khi lấy listening sessions theo thời gian: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu theo thời gian"));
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
     * Xóa sessions theo userId, activityType, activityId, exerciseType
     */
    @DeleteMapping("/users/{userId}/sessions")
    public ResponseEntity<ApiResponse<Object>> deleteSessionsByFilters(
            @PathVariable String userId,
            @RequestParam String activityType,
            @RequestParam Long activityId,
            @RequestParam String exerciseType) {
        try {
            log.info("Xóa sessions cho user: {}, activityType: {}, activityId: {}, exerciseType: {}", 
                userId, activityType, activityId, exerciseType);
            
            int deletedCount = practicingSessionService.deleteSessionsByFilters(userId, activityType, activityId, exerciseType);
            
            return ResponseEntity.ok(
                ApiResponse.builder()
                    .success(true)
                    .message("Xóa " + deletedCount + " sessions thành công")
                    .data(deletedCount)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi xóa sessions cho user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }



}