package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.FeedbackDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.Feedback;
import com.fit.progresstrackingservice.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller quản lý Feedback - Đánh giá và phản hồi
 * Cung cấp các API để quản lý feedback từ user về các hoạt động học tập
 */
@Slf4j
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FeedbackController {
    
    private final FeedbackService feedbackService;
    
    /**
     * Tạo feedback mới
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Feedback>> createFeedback(
            @Valid @RequestBody FeedbackDTO feedbackDTO) {
        try {
            log.info("Tạo feedback mới cho user: {}, sessionType: {}", 
                feedbackDTO.getUserId(), feedbackDTO.getSessionType());
            
            Feedback feedback = feedbackService.createFeedback(feedbackDTO);
            
            return ResponseEntity.ok(
                ApiResponse.<Feedback>builder()
                    .success(true)
                    .message("Tạo feedback thành công")
                    .data(feedback)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi tạo feedback: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<Feedback>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Cập nhật feedback
     */
    @PutMapping("/{feedbackId}")
    public ResponseEntity<ApiResponse<Feedback>> updateFeedback(
            @PathVariable Long feedbackId,
            @Valid @RequestBody FeedbackDTO feedbackDTO) {
        try {
            log.info("Cập nhật feedback: {}", feedbackId);
            
            Feedback updatedFeedback = feedbackService.updateFeedback(feedbackId, feedbackDTO);
            
            return ResponseEntity.ok(
                ApiResponse.<Feedback>builder()
                    .success(true)
                    .message("Cập nhật feedback thành công")
                    .data(updatedFeedback)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật feedback {}: {}", feedbackId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<Feedback>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thông tin chi tiết một feedback
     */
    @GetMapping("/{feedbackId}")
    public ResponseEntity<ApiResponse<Feedback>> getFeedback(@PathVariable Long feedbackId) {
        try {
            log.info("Lấy thông tin feedback: {}", feedbackId);
            
            return feedbackService.getFeedbackById(feedbackId)
                .map(feedback -> ResponseEntity.ok(
                    ApiResponse.<Feedback>builder()
                        .success(true)
                        .message("Lấy thông tin feedback thành công")
                        .data(feedback)
                        .timestamp(LocalDateTime.now())
                        .build()))
                .orElse(ResponseEntity.notFound().build());
                
        } catch (Exception e) {
            log.error("Lỗi khi lấy feedback {}: {}", feedbackId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<Feedback>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy tất cả feedback của user
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<List<Feedback>>> getUserFeedback(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            log.info("Lấy danh sách feedback của user: {} (page: {}, size: {})", 
                userId, page, size);
            
            List<Feedback> feedbackList = feedbackService.getFeedbackByUserId(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<Feedback>>builder()
                    .success(true)
                    .message("Lấy danh sách feedback thành công")
                    .data(feedbackList)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy feedback của user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<Feedback>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy feedback theo session type (LISTENING, SPEAKING, READING, WRITING, PRACTICING)
     */
    @GetMapping("/users/{userId}/session-type/{sessionType}")
    public ResponseEntity<ApiResponse<List<Feedback>>> getFeedbackBySessionType(
            @PathVariable String userId,
            @PathVariable String sessionType) {
        try {
            log.info("Lấy feedback theo session type {} cho user: {}", sessionType, userId);
            
            List<Feedback> feedbackList = feedbackService.getFeedbackByUserIdAndSessionType(userId, sessionType);
            
            return ResponseEntity.ok(
                ApiResponse.<List<Feedback>>builder()
                    .success(true)
                    .message("Lấy feedback theo session type thành công")
                    .data(feedbackList)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy feedback theo session type {} cho user {}: {}", sessionType, userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<Feedback>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy feedback theo session ID
     */
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<List<Feedback>>> getFeedbackBySessionId(@PathVariable Long sessionId) {
        try {
            log.info("Lấy feedback cho session: {}", sessionId);
            
            List<Feedback> feedbackList = feedbackService.getFeedbackBySessionId(sessionId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<Feedback>>builder()
                    .success(true)
                    .message("Lấy feedback theo session thành công")
                    .data(feedbackList)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy feedback cho session {}: {}", sessionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<Feedback>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy feedback theo rating (điểm đánh giá)
     */
    @GetMapping("/users/{userId}/rating/{rating}")
    public ResponseEntity<ApiResponse<List<Feedback>>> getFeedbackByRating(
            @PathVariable String userId,
            @PathVariable Integer rating) {
        try {
            log.info("Lấy feedback rating {} cho user: {}", rating, userId);
            
            List<Feedback> feedbackList = feedbackService.getFeedbackByUserIdAndRating(userId, rating);
            
            return ResponseEntity.ok(
                ApiResponse.<List<Feedback>>builder()
                    .success(true)
                    .message("Lấy feedback theo rating thành công")
                    .data(feedbackList)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy feedback rating {} cho user {}: {}", rating, userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<Feedback>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thống kê feedback của user
     */
    @GetMapping("/users/{userId}/stats")
    public ResponseEntity<ApiResponse<Object>> getUserFeedbackStats(@PathVariable String userId) {
        try {
            log.info("Lấy thống kê feedback cho user: {}", userId);
            
            var stats = feedbackService.getUserFeedbackStats(userId);
            
            return ResponseEntity.ok(
                ApiResponse.builder()
                    .success(true)
                    .message("Lấy thống kê feedback thành công")
                    .data(stats)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê feedback cho user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy feedback gần đây của user
     */
    @GetMapping("/users/{userId}/recent")
    public ResponseEntity<ApiResponse<List<Feedback>>> getRecentFeedback(
            @PathVariable String userId,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            log.info("Lấy {} feedback gần đây của user: {}", limit, userId);
            
            List<Feedback> recentFeedback = feedbackService.getRecentFeedback(userId, limit);
            
            return ResponseEntity.ok(
                ApiResponse.<List<Feedback>>builder()
                    .success(true)
                    .message("Lấy feedback gần đây thành công")
                    .data(recentFeedback)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy feedback gần đây của user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<Feedback>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thống kê feedback tổng quát (cho admin)
     */
    @GetMapping("/admin/stats")
    public ResponseEntity<ApiResponse<Object>> getOverallFeedbackStats() {
        try {
            log.info("Lấy thống kê feedback tổng quát");
            
            var stats = feedbackService.getOverallFeedbackStats();
            
            return ResponseEntity.ok(
                ApiResponse.builder()
                    .success(true)
                    .message("Lấy thống kê feedback tổng quát thành công")
                    .data(stats)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê feedback tổng quát: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Xóa feedback
     */
    @DeleteMapping("/{feedbackId}")
    public ResponseEntity<ApiResponse<Void>> deleteFeedback(@PathVariable Long feedbackId) {
        try {
            log.info("Xóa feedback: {}", feedbackId);
            
            feedbackService.deleteFeedback(feedbackId);
            
            return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                    .success(true)
                    .message("Xóa feedback thành công")
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi xóa feedback {}: {}", feedbackId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<Void>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
}