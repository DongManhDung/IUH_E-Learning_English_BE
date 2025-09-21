package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.ReadingSessionDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.ReadingSession;
import com.fit.progresstrackingservice.service.ReadingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller quản lý Reading Session - Tiến độ luyện tập kỹ năng đọc
 * Cung cấp các API để theo dõi và quản lý phiên học đọc của user
 */
@Slf4j
@RestController
@RequestMapping("/api/reading")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReadingController {
    
    private final ReadingSessionService readingSessionService;
    
    /**
     * Tạo session đọc mới
     */
    @PostMapping("/sessions")
    public ResponseEntity<ApiResponse<ReadingSession>> createSession(
            @Valid @RequestBody ReadingSessionDTO sessionDTO) {
        try {
            log.info("Tạo reading session mới cho user: {}, readingId: {}", 
                sessionDTO.getUserId(), sessionDTO.getReadingId());
            
            ReadingSession session = readingSessionService.createSession(sessionDTO);
            
            return ResponseEntity.ok(
                ApiResponse.<ReadingSession>builder()
                    .success(true)
                    .message("Tạo reading session thành công")
                    .data(session)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi tạo reading session: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<ReadingSession>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Cập nhật kết quả reading session
     */
    @PutMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<ReadingSession>> updateSession(
            @PathVariable Long sessionId,
            @Valid @RequestBody ReadingSessionDTO sessionDTO) {
        try {
            log.info("Cập nhật reading session: {}", sessionId);
            
            ReadingSession updatedSession = readingSessionService.updateSession(sessionId, sessionDTO);
            
            return ResponseEntity.ok(
                ApiResponse.<ReadingSession>builder()
                    .success(true)
                    .message("Cập nhật reading session thành công")
                    .data(updatedSession)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật reading session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<ReadingSession>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thông tin chi tiết một reading session
     */
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<ReadingSession>> getSession(@PathVariable Long sessionId) {
        try {
            log.info("Lấy thông tin reading session: {}", sessionId);
            
            return readingSessionService.getSessionById(sessionId)
                .map(session -> ResponseEntity.ok(
                    ApiResponse.<ReadingSession>builder()
                        .success(true)
                        .message("Lấy thông tin reading session thành công")
                        .data(session)
                        .timestamp(LocalDateTime.now())
                        .build()))
                .orElse(ResponseEntity.notFound().build());
                
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<ReadingSession>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy tất cả reading session của user
     */
    @GetMapping("/users/{userId}/sessions")
    public ResponseEntity<ApiResponse<List<ReadingSession>>> getUserSessions(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            log.info("Lấy danh sách reading sessions của user: {} (page: {}, size: {})", 
                userId, page, size);
            
            List<ReadingSession> sessions = readingSessionService.getSessionsByUserId(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<ReadingSession>>builder()
                    .success(true)
                    .message("Lấy danh sách reading sessions thành công")
                    .data(sessions)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy reading sessions của user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<ReadingSession>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy reading sessions theo readingId (tất cả user làm bài đọc này)
     */
    @GetMapping("/readings/{readingId}/sessions")
    public ResponseEntity<ApiResponse<List<ReadingSession>>> getSessionsByReadingId(
            @PathVariable Long readingId) {
        try {
            log.info("Lấy danh sách sessions cho reading: {}", readingId);
            
            List<ReadingSession> sessions = readingSessionService.getSessionsByReadingId(readingId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<ReadingSession>>builder()
                    .success(true)
                    .message("Lấy danh sách sessions theo reading thành công")
                    .data(sessions)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy sessions theo readingId {}: {}", readingId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<ReadingSession>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Hoàn thành reading session với thời gian đọc và số câu hỏi
     */
    @PutMapping("/sessions/{sessionId}/complete")
    public ResponseEntity<ApiResponse<ReadingSession>> completeSession(
            @PathVariable Long sessionId,
            @RequestBody ReadingSessionDTO completionData) {
        try {
            log.info("Hoàn thành reading session: {}", sessionId);
            
            ReadingSession completedSession = readingSessionService.completeSession(sessionId, completionData);
            
            return ResponseEntity.ok(
                ApiResponse.<ReadingSession>builder()
                    .success(true)
                    .message("Hoàn thành reading session thành công")
                    .data(completedSession)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi hoàn thành reading session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<ReadingSession>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thống kê reading của user
     */
    @GetMapping("/users/{userId}/stats")
    public ResponseEntity<ApiResponse<Object>> getUserReadingStats(@PathVariable String userId) {
        try {
            log.info("Lấy thống kê reading cho user: {}", userId);
            
            var stats = readingSessionService.getUserStats(userId);
            
            return ResponseEntity.ok(
                ApiResponse.builder()
                    .success(true)
                    .message("Lấy thống kê reading thành công")
                    .data(stats)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê reading cho user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy reading sessions theo level (difficulty)
     */
    @GetMapping("/users/{userId}/sessions/level/{level}")
    public ResponseEntity<ApiResponse<List<ReadingSession>>> getSessionsByLevel(
            @PathVariable String userId,
            @PathVariable String level) {
        try {
            log.info("Lấy reading sessions theo level {} cho user: {}", level, userId);
            
            List<ReadingSession> sessions = readingSessionService.getSessionsByUserIdAndLevel(userId, level);
            
            return ResponseEntity.ok(
                ApiResponse.<List<ReadingSession>>builder()
                    .success(true)
                    .message("Lấy sessions theo level thành công")
                    .data(sessions)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy sessions theo level {} cho user {}: {}", level, userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<ReadingSession>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Xóa reading session
     */
    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> deleteSession(@PathVariable Long sessionId) {
        try {
            log.info("Xóa reading session: {}", sessionId);
            
            readingSessionService.deleteSession(sessionId);
            
            return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                    .success(true)
                    .message("Xóa reading session thành công")
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi xóa reading session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<Void>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
}