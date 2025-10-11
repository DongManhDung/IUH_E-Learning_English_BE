package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.SpeakingSessionDTO;
import com.fit.progresstrackingservice.dto.WritingSessionDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.SpeakingSession;
import com.fit.progresstrackingservice.entity.WritingSession;
import com.fit.progresstrackingservice.repository.WritingSessionRepository;
import com.fit.progresstrackingservice.service.WritingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller quản lý Writing Session - Tiến độ luyện tập kỹ năng viết
 * Cung cấp các API để theo dõi và quản lý phiên học viết của user
 */
@Slf4j
@RestController
@RequestMapping("/progress-tracking-service/api/writing")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WritingController {
    
    private final WritingSessionService writingSessionService;
    private final WritingSessionRepository writingSessionRepository;
    


    
    /**
     * Lấy thông tin chi tiết một writing session
     */
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<WritingSession>> getSession(@PathVariable Long sessionId) {
        try {
            log.info("Lấy thông tin writing session: {}", sessionId);
            
            return writingSessionService.getSessionById(sessionId)
                .map(session -> ResponseEntity.ok(
                    ApiResponse.<WritingSession>builder()
                        .success(true)
                        .message("Lấy thông tin writing session thành công")
                        .data(session)
                        .timestamp(LocalDateTime.now())
                        .build()))
                .orElse(ResponseEntity.notFound().build());
                
        } catch (Exception e) {
            log.error("Lỗi khi lấy writing session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<WritingSession>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy tất cả writing session của user
     */
    @GetMapping("/users/{userId}/sessions")
    public ResponseEntity<ApiResponse<List<WritingSession>>> getUserSessions(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            log.info("Lấy danh sách writing sessions của user: {} (page: {}, size: {})", 
                userId, page, size);
            
            List<WritingSession> sessions = writingSessionService.getSessionsByUserId(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<WritingSession>>builder()
                    .success(true)
                    .message("Lấy danh sách writing sessions thành công")
                    .data(sessions)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy writing sessions của user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<WritingSession>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy writing sessions theo writingId (tất cả user làm bài viết này)
     */
    @GetMapping("/writings/{writingId}/sessions")
    public ResponseEntity<ApiResponse<List<WritingSession>>> getSessionsByWritingId(
            @PathVariable String userId,
            @PathVariable Long writingId) {
        try {
            log.info("Lấy danh sách sessions cho writing: {}", writingId);
            
            List<WritingSession> sessions = writingSessionRepository.findByUserIdAndWritingId(userId,writingId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<WritingSession>>builder()
                    .success(true)
                    .message("Lấy danh sách sessions theo writing thành công")
                    .data(sessions)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy sessions theo writingId {}: {}", writingId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<WritingSession>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
//    lay thong tin user trong những ngày gần đây
    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<ApiResponse<List<WritingSession>>> getByUserRecent(@PathVariable String userId,
                                                                             @RequestParam(defaultValue = "10") int limit) {

        try {
            List<WritingSession> sessions = writingSessionService.getSessionByUseIdAndRecent(userId, limit);


            return ResponseEntity.ok(ApiResponse.success(sessions,
                    "Lấy speaking sessions gần đây thành công"));

        } catch (Exception e) {
            log.error("Lỗi khi lấy recent speaking sessions: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu sessions gần đây"));
        }
    }

    /**
     * Lấy thống kê writing của user
     */
    @GetMapping("/users/{userId}/stats")
    public ResponseEntity<ApiResponse<Object>> getUserWritingStats(@PathVariable String userId) {
        try {
            log.info("Lấy thống kê writing cho user: {}", userId);

            var stats = writingSessionService.getUserStats(userId);

            return ResponseEntity.ok(
                ApiResponse.builder()
                    .success(true)
                    .message("Lấy thống kê writing thành công")
                    .data(stats)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê writing cho user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
//

}