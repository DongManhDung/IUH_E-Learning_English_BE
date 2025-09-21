package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.AIConversationDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.AIConversation;
import com.fit.progresstrackingservice.service.AIConversationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller quản lý AI Conversation - Cuộc trò chuyện với AI
 * Cung cấp các API để theo dõi và quản lý cuộc hội thoại AI của user
 */
@Slf4j
@RestController
@RequestMapping("/api/ai-conversations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AIConversationController {
    
    private final AIConversationService aiConversationService;
    
    /**
     * Tạo cuộc trò chuyện AI mới
     */
    @PostMapping
    public ResponseEntity<ApiResponse<AIConversation>> createConversation(
            @Valid @RequestBody AIConversationDTO conversationDTO) {
        try {
            log.info("Tạo AI conversation mới cho user: {}", conversationDTO.getUserId());
            
            AIConversation conversation = aiConversationService.createConversation(conversationDTO);
            
            return ResponseEntity.ok(
                ApiResponse.<AIConversation>builder()
                    .success(true)
                    .message("Tạo AI conversation thành công")
                    .data(conversation)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi tạo AI conversation: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<AIConversation>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Cập nhật cuộc trò chuyện AI
     */
    @PutMapping("/{conversationId}")
    public ResponseEntity<ApiResponse<AIConversation>> updateConversation(
            @PathVariable Long conversationId,
            @Valid @RequestBody AIConversationDTO conversationDTO) {
        try {
            log.info("Cập nhật AI conversation: {}", conversationId);
            
            AIConversation updatedConversation = aiConversationService.updateConversation(conversationId, conversationDTO);
            
            return ResponseEntity.ok(
                ApiResponse.<AIConversation>builder()
                    .success(true)
                    .message("Cập nhật AI conversation thành công")
                    .data(updatedConversation)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật AI conversation {}: {}", conversationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<AIConversation>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thông tin chi tiết một AI conversation
     */
    @GetMapping("/{conversationId}")
    public ResponseEntity<ApiResponse<AIConversation>> getConversation(@PathVariable Long conversationId) {
        try {
            log.info("Lấy thông tin AI conversation: {}", conversationId);
            
            return aiConversationService.getConversationById(conversationId)
                .map(conversation -> ResponseEntity.ok(
                    ApiResponse.<AIConversation>builder()
                        .success(true)
                        .message("Lấy thông tin AI conversation thành công")
                        .data(conversation)
                        .timestamp(LocalDateTime.now())
                        .build()))
                .orElse(ResponseEntity.notFound().build());
                
        } catch (Exception e) {
            log.error("Lỗi khi lấy AI conversation {}: {}", conversationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<AIConversation>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy tất cả AI conversation của user
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<List<AIConversation>>> getUserConversations(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            log.info("Lấy danh sách AI conversations của user: {} (page: {}, size: {})", 
                userId, page, size);
            
            List<AIConversation> conversations = aiConversationService.getConversationsByUserId(userId);
            
            return ResponseEntity.ok(
                ApiResponse.<List<AIConversation>>builder()
                    .success(true)
                    .message("Lấy danh sách AI conversations thành công")
                    .data(conversations)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy AI conversations của user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<AIConversation>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy conversations theo topic/chủ đề
     */
    @GetMapping("/users/{userId}/topic/{topic}")
    public ResponseEntity<ApiResponse<List<AIConversation>>> getConversationsByTopic(
            @PathVariable String userId,
            @PathVariable String topic) {
        try {
            log.info("Lấy AI conversations theo topic {} cho user: {}", topic, userId);
            
            List<AIConversation> conversations = aiConversationService.getConversationsByUserIdAndTopic(userId, topic);
            
            return ResponseEntity.ok(
                ApiResponse.<List<AIConversation>>builder()
                    .success(true)
                    .message("Lấy conversations theo topic thành công")
                    .data(conversations)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy conversations theo topic {} cho user {}: {}", topic, userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<AIConversation>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Kết thúc cuộc trò chuyện AI
     */
    @PutMapping("/{conversationId}/end")
    public ResponseEntity<ApiResponse<AIConversation>> endConversation(
            @PathVariable Long conversationId,
            @RequestBody AIConversationDTO endData) {
        try {
            log.info("Kết thúc AI conversation: {}", conversationId);
            
            AIConversation endedConversation = aiConversationService.endConversation(conversationId, endData);
            
            return ResponseEntity.ok(
                ApiResponse.<AIConversation>builder()
                    .success(true)
                    .message("Kết thúc AI conversation thành công")
                    .data(endedConversation)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi kết thúc AI conversation {}: {}", conversationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<AIConversation>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy thống kê AI conversation của user
     */
    @GetMapping("/users/{userId}/stats")
    public ResponseEntity<ApiResponse<Object>> getUserConversationStats(@PathVariable String userId) {
        try {
            log.info("Lấy thống kê AI conversation cho user: {}", userId);
            
            var stats = aiConversationService.getUserStats(userId);
            
            return ResponseEntity.ok(
                ApiResponse.builder()
                    .success(true)
                    .message("Lấy thống kê AI conversation thành công")
                    .data(stats)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê AI conversation cho user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Lấy các conversation gần đây của user
     */
    @GetMapping("/users/{userId}/recent")
    public ResponseEntity<ApiResponse<List<AIConversation>>> getRecentConversations(
            @PathVariable String userId,
            @RequestParam(defaultValue = "5") int limit) {
        try {
            log.info("Lấy {} conversations gần đây của user: {}", limit, userId);
            
            List<AIConversation> recentConversations = aiConversationService.getRecentConversations(userId, limit);
            
            return ResponseEntity.ok(
                ApiResponse.<List<AIConversation>>builder()
                    .success(true)
                    .message("Lấy conversations gần đây thành công")
                    .data(recentConversations)
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi lấy conversations gần đây của user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<List<AIConversation>>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
    
    /**
     * Xóa AI conversation
     */
    @DeleteMapping("/{conversationId}")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(@PathVariable Long conversationId) {
        try {
            log.info("Xóa AI conversation: {}", conversationId);
            
            aiConversationService.deleteConversation(conversationId);
            
            return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                    .success(true)
                    .message("Xóa AI conversation thành công")
                    .timestamp(LocalDateTime.now())
                    .build()
            );
        } catch (Exception e) {
            log.error("Lỗi khi xóa AI conversation {}: {}", conversationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<Void>builder()
                    .success(false)
                    .message("Lỗi hệ thống: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
}