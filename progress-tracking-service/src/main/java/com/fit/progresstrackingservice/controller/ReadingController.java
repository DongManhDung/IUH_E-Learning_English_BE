package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.ReadingSessionDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.ReadingSession;
import com.fit.progresstrackingservice.entity.WritingSession;
import com.fit.progresstrackingservice.repository.ReadingSessionRepository;
import com.fit.progresstrackingservice.service.ReadingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Controller quản lý Reading Session - Tiến độ luyện tập kỹ năng đọc
 * Cung cấp các API để theo dõi và quản lý phiên học đọc của user
 */
@Slf4j
@RestController
@RequestMapping("/progress-tracking/api/reading")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReadingController {
    
    private final ReadingSessionService readingSessionService;
    private final ReadingSessionRepository readingSessionRepository;
    

/*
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
            @PathVariable String userId) {
        try {
            log.info("Lấy danh sách reading sessions của user: {}",
                userId);
            
            List<ReadingSession> sessions = readingSessionRepository.findByUserId(userId);
            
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
//    lay thong tin rreading by userId with day recent

    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<ApiResponse<List<ReadingSession>>> getByUserRecent(@PathVariable String userId,
                                                                             @RequestParam(defaultValue = "10") int limit) {

        try {
            List<ReadingSession> sessions = readingSessionService.getSessionsByUserAndDateRange(userId,limit);


            return ResponseEntity.ok(ApiResponse.success(sessions,
                    "Lấy speaking sessions gần đây thành công"));

        } catch (Exception e) {
            log.error("Lỗi khi lấy recent speaking sessions: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu sessions gần đây"));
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


}