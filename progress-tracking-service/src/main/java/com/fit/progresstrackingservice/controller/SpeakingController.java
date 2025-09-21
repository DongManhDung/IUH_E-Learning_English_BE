package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.SpeakingSessionDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.SpeakingSession;
import com.fit.progresstrackingservice.service.SpeakingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller để quản lý API liên quan đến Speaking Progress
 * Cung cấp endpoints để truy vấn và phân tích tiến độ speaking
 */
@RestController
@RequestMapping("/progress-tracking/api/speaking")
@RequiredArgsConstructor
@Slf4j
public class SpeakingController {
    
    private final SpeakingSessionService speakingSessionService;
    
    /**
     * Lấy tất cả speaking sessions của user
     * GET /progress-tracking/api/speaking/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<SpeakingSessionDTO>>> getUserSpeakingSessions(
            @PathVariable Long userId) {
        
        try {
            List<SpeakingSession> sessions = speakingSessionService.getSessionsByUserId(userId);
            List<SpeakingSessionDTO> sessionDTOs = sessions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(sessionDTOs, 
                    "Lấy danh sách speaking sessions thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking sessions cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu speaking sessions"));
        }
    }
    
    /**
     * Lấy speaking session theo ID
     * GET /progress-tracking/api/speaking/{sessionId}
     */
    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<SpeakingSessionDTO>> getSpeakingSession(
            @PathVariable Long sessionId) {
        
        try {
            Optional<SpeakingSession> sessionOpt = speakingSessionService.getSessionById(sessionId);
            
            if (sessionOpt.isPresent()) {
                SpeakingSessionDTO dto = convertToDTO(sessionOpt.get());
                return ResponseEntity.ok(ApiResponse.success(dto, 
                        "Lấy thông tin speaking session thành công"));
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking session {}: {}", sessionId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thông tin speaking session"));
        }
    }
    
    /**
     * Lấy speaking sessions trong khoảng thời gian
     * GET /progress-tracking/api/speaking/user/{userId}/date-range
     */
    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<ApiResponse<List<SpeakingSessionDTO>>> getSessionsByDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            List<SpeakingSession> sessions = speakingSessionService
                    .getSessionsByUserAndDateRange(userId, startDate, endDate);
                    
            List<SpeakingSessionDTO> sessionDTOs = sessions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(sessionDTOs, 
                    "Lấy speaking sessions theo thời gian thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking sessions theo thời gian: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu theo thời gian"));
        }
    }
    
    /**
     * Lấy speaking sessions theo topic
     * GET /progress-tracking/api/speaking/user/{userId}/topic/{topicId}
     */
    @GetMapping("/user/{userId}/topic/{topicId}")
    public ResponseEntity<ApiResponse<List<SpeakingSessionDTO>>> getSessionsByTopic(
            @PathVariable Long userId,
            @PathVariable Long topicId) {
        
        try {
            List<SpeakingSession> sessions = speakingSessionService
                    .getSessionsByUserAndTopic(userId, topicId);
                    
            List<SpeakingSessionDTO> sessionDTOs = sessions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(sessionDTOs, 
                    "Lấy speaking sessions theo topic thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy speaking sessions theo topic: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu theo topic"));
        }
    }
    
    /**
     * Lấy sessions gần đây nhất
     * GET /progress-tracking/api/speaking/user/{userId}/recent
     */
    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<ApiResponse<List<SpeakingSessionDTO>>> getRecentSessions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<SpeakingSession> sessions = speakingSessionService.getRecentSessions(userId, limit);
            List<SpeakingSessionDTO> sessionDTOs = sessions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(sessionDTOs, 
                    "Lấy speaking sessions gần đây thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy recent speaking sessions: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu sessions gần đây"));
        }
    }
    
    /**
     * Lấy thống kê speaking của user
     * GET /progress-tracking/api/speaking/user/{userId}/stats
     */
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<ApiResponse<SpeakingStatsDTO>> getSpeakingStats(
            @PathVariable Long userId) {
        
        try {
            // Tính toán các thống kê
            Double avgAccuracy = speakingSessionService.calculateAverageAccuracy(userId);
            Long completedDialogues = speakingSessionService.countCompletedDialogues(userId);
            Long totalTime = speakingSessionService.calculateTotalSpeakingTime(userId);
            Double highestAccuracy = speakingSessionService.getHighestAccuracy(userId);
            Double improvementTrend = speakingSessionService.calculateImprovementTrend(userId, 30);
            
            SpeakingStatsDTO stats = SpeakingStatsDTO.builder()
                    .userId(userId)
                    .averageAccuracy(avgAccuracy)
                    .completedDialogueCount(completedDialogues)
                    .totalSpeakingTimeSeconds(totalTime)
                    .highestAccuracy(highestAccuracy)
                    .improvementTrend(improvementTrend)
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success(stats, 
                    "Lấy thống kê speaking thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê speaking cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thống kê speaking"));
        }
    }
    
    /**
     * Xóa speaking session
     * DELETE /progress-tracking/api/speaking/{sessionId}
     */
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> deleteSpeakingSession(
            @PathVariable Long sessionId,
            @RequestParam Long userId) {
        
        try {
            boolean deleted = speakingSessionService.deleteSession(sessionId, userId);
            
            if (deleted) {
                return ResponseEntity.ok(ApiResponse.success("Xóa speaking session thành công"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Không tìm thấy session hoặc không có quyền xóa"));
            }
            
        } catch (Exception e) {
            log.error("Lỗi khi xóa speaking session {}: {}", sessionId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể xóa speaking session"));
        }
    }
    
    /**
     * Chuyển đổi Entity sang DTO
     */
    private SpeakingSessionDTO convertToDTO(SpeakingSession session) {
        return SpeakingSessionDTO.builder()
                .id(session.getId())
                .userId(session.getUserId())
                .topicId(session.getTopicId())
                .dialogueId(session.getDialogueId())
                .status(session.getStatus())
                .accuracyPercent(session.getAccuracyPercent())
                .difficulty(session.getDifficulty())
                .isCompleted(session.getIsCompleted())
                .startTime(session.getStartTime())
                .completedAt(session.getCompletedAt())
                .feedback(session.getFeedback())
                .build();
    }
    
    /**
     * DTO cho thống kê speaking
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SpeakingStatsDTO {
        private Long userId;
        private Double averageAccuracy; // độ chính xác trung bình
        private Long completedDialogueCount; // số dialogue hoàn thành
        private Long totalSpeakingTimeSeconds; // tổng thời gian speaking
        private Double highestAccuracy; // accuracy cao nhất
        private Double improvementTrend; // xu hướng cải thiện (30 ngày gần nhất)
    }
}