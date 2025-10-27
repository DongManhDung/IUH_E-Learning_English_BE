package com.fit.progresstrackingservice.controller;

import com.fit.progresstrackingservice.dto.IncorrectQuestionDTO;
import com.fit.progresstrackingservice.dto.ListeningToeicSessionDTO;
import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.dto.stats.AnalyticStatsDTO;
import com.fit.progresstrackingservice.entity.ListeningToeicSession;
import com.fit.progresstrackingservice.service.ListeningToeicSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/progress-tracking-service/api/listening-toeic")
@RequiredArgsConstructor
@Slf4j
public class ListeningToeicController {
    private final ListeningToeicSessionService listeningToeicSessionService;
    @GetMapping("userId/{UserId}")
    public ResponseEntity<ApiResponse<List<ListeningToeicSessionDTO>>> getUserListeningToeicSession(@PathVariable String userId) {
        try {List<ListeningToeicSession> sessions=listeningToeicSessionService.getSessionsByUserId(userId);
            List<ListeningToeicSessionDTO> sessDTOs=sessions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(sessDTOs,
                    "Lấy danh sách listening sessions thành công"));

        } catch (Exception e) {
            log.error("Lỗi khi lấy listening sessions cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu listening sessions"));

        }
    }
    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<ApiResponse<List<ListeningToeicSessionDTO>>> getSessionsByDateRange(
            @PathVariable String userId,
            @RequestParam(defaultValue = "10") int limit) {

        try {
            List<ListeningToeicSession> sessions = listeningToeicSessionService.getUserIdDateRecent(userId,limit);

            List<ListeningToeicSessionDTO> sessionDTOs = sessions.stream()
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
     * Lấy thống kê listening của user
     * GET /progress-tracking/api/listening/user/{userId}/stats
     */
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<ApiResponse<AnalyticStatsDTO>> getListeningStats(
            @PathVariable String userId) {

        try {
            // Tính toán các thống kê
            Double avgAccuracy = listeningToeicSessionService.calculateAverageAccuracy(userId);
            Long totalTime = listeningToeicSessionService.calculateTotalStudyTime(userId);
            Long completedTests = listeningToeicSessionService.countCompletedTests(userId);
            Double highestScore = listeningToeicSessionService.getHighestScore(userId);

            AnalyticStatsDTO stats = AnalyticStatsDTO.builder()
                    .userId(userId)
                    .averageAccuracy(avgAccuracy)
                    .totalTimeSeconds(totalTime)
                    .completedCount(completedTests)
                    .highestAccuracy(highestScore)
                    .build();

            return ResponseEntity.ok(ApiResponse.success(stats,
                    "Lấy thống kê listening thành công"));

        } catch (Exception e) {
            log.error("Lỗi khi lấy thống kê listening cho user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy thống kê listening"));
        }
    }

    private ListeningToeicSessionDTO convertToDTO(ListeningToeicSession session) {
        return ListeningToeicSessionDTO.builder()
                .id(session.getId())
                .userId(session.getUserId())
                .partName(session.getPartName())
                .completionPercentage(session.getCompletionPercentage())
                .wrongCount(session.getWrongCount())
                .incorrectQuestions(
                        session.getIncorrectQuestions().stream()
                                .map(incorrect -> new IncorrectQuestionDTO(
                                        incorrect.getQuestionId(),
                                        incorrect.getSelectedAnswer()
                                ))
                                .collect(Collectors.toList())
                )
                .totalQuestions(session.getTotalQuestions())
                .score(session.getScore())
                .totalQuestions(session.getTotalQuestions())
                .correctAnswers(session.getCorrectAnswers())
                .timeSpent(session.getTimeSpent())
                .startTime(session.getStartTime())
                .completedAt(session.getCompletedAt())
                .status(session.getStatus())
                .build();
    }

}
