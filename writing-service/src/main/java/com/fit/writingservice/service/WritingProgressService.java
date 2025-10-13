package com.fit.writingservice.service;

import com.fit.writingservice.dto.WritingProgressDto;
import com.fit.writingservice.entity.Writing;
import com.fit.writingservice.repository.WritingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WritingProgressService {
    
    private final MessageProducer messageProducer;
    private final WritingRepository writingRepository;
    

    /**
     * Bắt đầu writing mới
     */
    public WritingProgressDto startWriting(String userId, Long writingId) {

        WritingProgressDto progress = new WritingProgressDto(userId, writingId);
        // Send start message
        messageProducer.sendWritingStarted(userId, writingId);
        
        return progress;
    }

    //    submit writing
    public  WritingProgressDto submitWriting(String userId, Long writingId,String content) {
        Writing writing = writingRepository.findById(writingId).orElseThrow(()->new RuntimeException(
                "Writing not found with id:"+writingId));

        return messageProducer.sendWritingSubmitted(userId,writingId,content);

    }
    
    /**
     * Cập nhật kết quả đánh giá từ AI/Teacher
     */
    public WritingProgressDto completedwritingEvaluation(String userId, Long writingId, Double totalScore,
                                             Long grammaticalAccuracy, String rewrittenContent, 
                                             String strengths, String weaknesses, String commentEval) {
     WritingProgressDto progress=WritingProgressDto.builder()
             .userId(userId)
             .writingId(writingId)
             .totalScore(totalScore)
             .grammaticalAccuracy(grammaticalAccuracy)
             .rewrittenContent(rewrittenContent)
             .strengths(strengths)
             .weaknesses(weaknesses)
             .endTime(LocalDateTime.now())
             .commentEval(commentEval)
             .completedAt(LocalDateTime.now())
             .isCompleted(true)
             .status("EVALUATED")
             .build();

        // Send evaluation message
        messageProducer.sendWritingEvaluated(userId, writingId, totalScore, grammaticalAccuracy, 
                                           rewrittenContent, strengths, weaknesses, commentEval);
        
        log.info(" Updated evaluation for user: {} writingId: {} - Score: {}", userId, writingId, totalScore);
        
        return progress;
    }


}