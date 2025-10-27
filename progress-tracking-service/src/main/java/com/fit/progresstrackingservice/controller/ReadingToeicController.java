package com.fit.progresstrackingservice.controller;


import com.fit.progresstrackingservice.dto.response.ApiResponse;
import com.fit.progresstrackingservice.entity.ReadingToeicSession;
import com.fit.progresstrackingservice.repository.ReadingSessionToeicRepository;
import com.fit.progresstrackingservice.service.ReadingToeicSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/progress-tracking-service/api/reading-toeic")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReadingToeicController {
    private final ReadingToeicSessionService readingSessionService;
    private final ReadingSessionToeicRepository readingSessionRepository;


    @GetMapping("/users/{userId}/sessions")
    public ResponseEntity<ApiResponse<List<ReadingToeicSession>>> getUserToeicSessions(
            @PathVariable String userId) {
        try {
            log.info("Lấy danh sách reading sessions của user: {}",
                    userId);
            List<ReadingToeicSession> sessions = readingSessionRepository.findByUserId(userId);

            return ResponseEntity.ok(ApiResponse.success(sessions,
                    "Lấy danh sách listening sessions thành công"));

        } catch (Exception e) {
            log.error("Lỗi khi lấy reading sessions của user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Không thể lấy dữ liệu listening sessions"));

        }
    }
    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<ApiResponse<List<ReadingToeicSession>>> getByUserRecent(@PathVariable String userId,
                                                                             @RequestParam(defaultValue = "10") int limit) {

        try {
            List<ReadingToeicSession> sessions = readingSessionService.getSessionsByUserAndDateRange(userId,limit);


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
