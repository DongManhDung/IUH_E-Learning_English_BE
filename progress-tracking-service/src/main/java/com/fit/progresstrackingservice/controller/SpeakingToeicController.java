package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.SpeakingToeicSessionDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.dto.stats.AnalyticStatsDTO;
import com.fit.progresstrackingservice.entity.SpeakingToeicSession;
import com.fit.progresstrackingservice.service.SpeakingToeicSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/progress-tracking-service/api/speaking-toeic")
@RequiredArgsConstructor
@Slf4j
public class SpeakingToeicController {
    private final SpeakingToeicSessionService speakingToeicSessionService;
    /**
     * Lấy tất cả speaking sessions của user
     * GET /progress-tracking/api/speaking/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<SpeakingToeicSessionDTO>>> getUserSpeakingSessions(
            @PathVariable String userId) {

        try {
            List<SpeakingToeicSession> sessions = speakingToeicSessionService.getSessionsByUserId(userId);
            List<SpeakingToeicSessionDTO> sessionDTOs = sessions.stream()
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
    public ResponseEntity<ApiResponse<SpeakingToeicSessionDTO>> getSpeakingSession(
            @PathVariable Long sessionId) {

        try {
            Optional<SpeakingToeicSession> sessionOpt = speakingToeicSessionService.getSessionById(sessionId);

            if (sessionOpt.isPresent()) {
                SpeakingToeicSessionDTO dto = convertToDTO(sessionOpt.get());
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
    public ResponseEntity<ApiResponse<List<SpeakingToeicSessionDTO>>> getSessionsByDateRange(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        try {
            List<SpeakingToeicSession> sessions = speakingToeicSessionService
                    .getSessionsByUserAndDateRange(userId, startDate, endDate);

            List<SpeakingToeicSessionDTO> sessionDTOs = sessions.stream()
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
     * Lấy sessions gần đây nhất
     * GET /progress-tracking/api/speaking/user/{userId}/recent
     */
    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<ApiResponse<List<SpeakingToeicSessionDTO>>> getRecentSessions(
            @PathVariable String userId,
            @RequestParam(defaultValue = "10") int limit) {

        try {
            List<SpeakingToeicSession> sessions = speakingToeicSessionService.getRecentSessions(userId, limit);
            List<SpeakingToeicSessionDTO> sessionDTOs = sessions.stream()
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
    public ResponseEntity<ApiResponse<AnalyticStatsDTO>> getSpeakingStats(
            @PathVariable String userId) {

        try {
            // Tính toán các thống kê
            Double avgAccuracy = speakingToeicSessionService.calculateAverageAccuracy(userId);
            Long completedDialogues = speakingToeicSessionService.countCompletedDialogues(userId);
            Long totalTime = speakingToeicSessionService.calculateTotalSpeakingTime(userId);
            Double highestAccuracy = speakingToeicSessionService.getHighestAccuracy(userId);
            Double improvementTrend = speakingToeicSessionService.calculateImprovementTrend(userId, 30);

            AnalyticStatsDTO stats = AnalyticStatsDTO.builder()
                    .userId(userId)
                    .averageAccuracy(avgAccuracy)
                    .completedCount(completedDialogues)
                    .totalTimeSeconds(totalTime)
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
            @RequestParam String userId) {

        try {
            boolean deleted = speakingToeicSessionService.deleteSession(sessionId, userId);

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
    private SpeakingToeicSessionDTO convertToDTO(SpeakingToeicSession session) {
        return SpeakingToeicSessionDTO.builder()
                .id(session.getId())
                .userId(session.getUserId())
                .questionId(session.getQuestionId())
                .status(session.getStatus())
                .questionType(session.getQuestionType())
                .resultDiagues(session.getResultDiagues())
                .startTime(session.getStartTime())
                .completedAt(session.getCompletedAt())
                .build();
    }
}
