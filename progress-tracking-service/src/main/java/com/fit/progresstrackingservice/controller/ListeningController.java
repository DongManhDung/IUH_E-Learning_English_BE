package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.ListeningSessionDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.ListeningSession;
import com.fit.progresstrackingservice.service.ListeningSessionService;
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
 * Controller để quản lý API liên quan đến Listening Progress
 * Cung cấp endpoints để truy vấn và phân tích tiến độ listening
 */
@RestController
@RequestMapping("/progress-tracking/api/listening")
@RequiredArgsConstructor
@Slf4j
public class ListeningController {
    
    private final ListeningSessionService listeningSessionService;
    
    /**
     * Lấy tất cả listening sessions của user
     * GET /progress-tracking/api/listening/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<ListeningSessionDTO>>> getUserListeningSessions(
            @PathVariable Long userId) {
        
        try {
            List<ListeningSession> sessions = listeningSessionService.getSessionsByUserId(userId);
            List<ListeningSessionDTO> sessionDTOs = sessions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(sessionDTOs, 
                    "Lấy danh sách listening sessions thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy listening sessions cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu listening sessions"));
        }
    }
    
    /**
     * Lấy listening session theo ID
     * GET /progress-tracking/api/listening/{sessionId}
     */
    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<ListeningSessionDTO>> getListeningSession(
            @PathVariable Long sessionId) {
        
        try {
            Optional<ListeningSession> sessionOpt = listeningSessionService.getSessionById(sessionId);
            
            if (sessionOpt.isPresent()) {
                ListeningSessionDTO dto = convertToDTO(sessionOpt.get());
                return ResponseEntity.ok(ApiResponse.success(dto, 
                        "Lấy thông tin listening session thành công"));
            } else {
                return ResponseEntity.notFound()
                        .build();
            }
            
        } catch (Exception e) {
            log.error("Lỗi khi lấy listening session {}: {}", sessionId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thông tin listening session"));
        }
    }
    
    /**
     * Lấy listening sessions trong khoảng thời gian
     * GET /progress-tracking/api/listening/user/{userId}/date-range
     */
    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<ApiResponse<List<ListeningSessionDTO>>> getSessionsByDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            List<ListeningSession> sessions = listeningSessionService
                    .getSessionsByUserAndDateRange(userId, startDate, endDate);
                    
            List<ListeningSessionDTO> sessionDTOs = sessions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(sessionDTOs, 
                    "Lấy listening sessions theo thời gian thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy listening sessions theo thời gian: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu theo thời gian"));
        }
    }
    
    /**
     * Lấy sessions gần đây nhất của user
     * GET /progress-tracking/api/listening/user/{userId}/recent
     */
    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<ApiResponse<List<ListeningSessionDTO>>> getRecentSessions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<ListeningSession> sessions = listeningSessionService.getRecentSessions(userId, limit);
            List<ListeningSessionDTO> sessionDTOs = sessions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(sessionDTOs, 
                    "Lấy listening sessions gần đây thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy recent listening sessions: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu sessions gần đây"));
        }
    }
    
    /**
     * Lấy thống kê listening của user
     * GET /progress-tracking/api/listening/user/{userId}/stats
     */
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<ApiResponse<ListeningStatsDTO>> getListeningStats(
            @PathVariable Long userId) {
        
        try {
            // Tính toán các thống kê
            Double avgAccuracy = listeningSessionService.calculateAverageAccuracy(userId);
            Long totalTime = listeningSessionService.calculateTotalStudyTime(userId);
            Long completedTests = listeningSessionService.countCompletedTests(userId);
            Double highestScore = listeningSessionService.getHighestScore(userId);
            
            ListeningStatsDTO stats = ListeningStatsDTO.builder()
                    .userId(userId)
                    .averageAccuracy(avgAccuracy)
                    .totalStudyTimeSeconds(totalTime)
                    .completedTestCount(completedTests)
                    .highestScore(highestScore)
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success(stats, 
                    "Lấy thống kê listening thành công"));
                    
        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê listening cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thống kê listening"));
        }
    }
    
    /**
     * Xóa listening session
     * DELETE /progress-tracking/api/listening/{sessionId}
     */
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> deleteListeningSession(
            @PathVariable Long sessionId,
            @RequestParam Long userId) {
        
        try {
            boolean deleted = listeningSessionService.deleteSession(sessionId, userId);
            
            if (deleted) {
                return ResponseEntity.ok(ApiResponse.success("Xóa listening session thành công"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Không tìm thấy session hoặc không có quyền xóa"));
            }
            
        } catch (Exception e) {
            log.error("Lỗi khi xóa listening session {}: {}", sessionId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể xóa listening session"));
        }
    }
    
    /**
     * Chuyển đổi Entity sang DTO
     * Ẩn các thông tin nhạy cảm và format dữ liệu phù hợp cho client
     */
    private ListeningSessionDTO convertToDTO(ListeningSession session) {
        return ListeningSessionDTO.builder()
                .id(session.getId())
                .userId(session.getUserId())
                .conversationId(session.getConversationId())
                .testId(session.getTestId())
                .partName(session.getPartName())
                .testTitle(session.getTestTitle())
                .score(session.getScore())
                .totalQuestions(session.getTotalQuestions())
                .correctAnswers(session.getCorrectAnswers())
                .accuracyPercent(session.getAccuracyPercent())
                .timeSpent(session.getTimeSpent())
                .startTime(session.getStartTime())
                .completedAt(session.getCompletedAt())
                .status(session.getStatus())
                .transcript(session.getTranscript())
                .build();
    }
    
    /**
     * DTO cho thống kê listening
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ListeningStatsDTO {
        private Long userId;
        private Double averageAccuracy; // độ chính xác trung bình
        private Long totalStudyTimeSeconds; // tổng thời gian học
        private Long completedTestCount; // số test hoàn thành
        private Double highestScore; // điểm cao nhất
    }
}