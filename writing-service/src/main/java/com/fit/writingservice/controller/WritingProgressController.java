package com.fit.writingservice.controller;

import com.fit.writingservice.dto.WritingProgressDto;
import com.fit.writingservice.service.WritingProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/writing-service/api/progress")
@RequiredArgsConstructor
public class WritingProgressController {
    
    private final WritingProgressService writingProgressService;
    
    /**
     * Bắt đầu writing mới
     * POST /writing-service/api/progress/writings/{writingId}/start
     */
    @PostMapping("/writings/{writingId}/start")
    public ResponseEntity<WritingProgressDto> startWriting(
            @PathVariable Long writingId,
            @RequestParam String userId) {
        
        WritingProgressDto progress = writingProgressService.startWriting(
                userId, writingId);
        
        return ResponseEntity.ok(progress);
    }
    
    /**
     * Submit bài viết để chấm điểm
     * POST /writing-service/api/progress/writings/{writingId}/submit
     */
    @PostMapping("/writings/{writingId}/submit")
    public ResponseEntity<WritingProgressDto> submitWriting(
            @PathVariable Long writingId,
            @RequestParam String userId,
            @RequestBody String finalContent) {
        
        WritingProgressDto progress = writingProgressService.submitWriting(userId, writingId, finalContent);
        
        if (progress == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(progress);
    }
    
    /**
     * Cập nhật kết quả đánh giá complete
     * PUT /writing-service/api/progress/writings/{writingId}/evaluation
     */
    @PutMapping("/writings/{writingId}/evaluation")
    public ResponseEntity<WritingProgressDto> updateEvaluation(
            @PathVariable Long writingId,
            @RequestParam String userId,
            @RequestParam Double totalScore,
            @RequestParam(required = false) Long grammaticalAccuracy,
            @RequestParam(required = false) String rewrittenContent,
            @RequestParam(required = false) String strengths,
            @RequestParam(required = false) String weaknesses,
            @RequestParam(required = false) String commentEval) {
        
        WritingProgressDto progress = writingProgressService.completedwritingEvaluation(
                userId, writingId, totalScore, grammaticalAccuracy, rewrittenContent, 
                strengths, weaknesses, commentEval);
        
        if (progress == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(progress);
    }


}