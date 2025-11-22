package com.fit.praticingservice.controller.progress;

import com.fit.praticingservice.dto.progress.CompletedActivityRequest;
import com.fit.praticingservice.dto.progress.PracticingProgressDto;
import com.fit.praticingservice.service.progress.PracticingProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/praticing-service/api/practicing/progress")
@RequiredArgsConstructor
public class PracticingProgressController {
    
    private final PracticingProgressService practicingProgressService;
    
    /**
     * Start a new practicing activity
     * POST /api/practicing/progress/start
     */
    @PostMapping("/start")
    public ResponseEntity<PracticingProgressDto> startActivity(
            @RequestParam String userId,
            @RequestParam String activityType, // word, grammar, sentence, video
            @RequestParam Long activityId,
            @RequestParam String exerciseType, // multiple_choice, scramble, matching, etc.
            @RequestParam(required = false, defaultValue = "medium") String difficulty,
            @RequestParam Integer totalQuestions) {
        
        PracticingProgressDto progress = practicingProgressService.startActivity(
                userId, activityType, activityId, exerciseType, difficulty, totalQuestions);
        
        return ResponseEntity.ok(progress);
    }
    
    /**
     * Submit an answer for a question
     * POST /api/practicing/progress/answer
     */
    @PostMapping("/answer")
    public ResponseEntity<Void> submitAnswer(
            @RequestParam String userId,
            @RequestParam String activityType,
            @RequestParam Long activityId,
            @RequestParam String exerciseType,
            @RequestParam Integer questionNumber,
            @RequestParam String questionText,
            @RequestParam String userAnswer,
            @RequestParam String correctAnswer,
            @RequestParam Boolean isCorrect,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false, defaultValue = "0.0") Double timeSpentSeconds) {
        
        practicingProgressService.submitAnswer(
                userId, activityType, activityId, exerciseType, questionNumber, 
                questionText, userAnswer, correctAnswer, isCorrect, questionType, timeSpentSeconds);
        
        return ResponseEntity.ok().build();
    }
    
    /**
     * Complete a practicing activity
     * POST /api/practicing/progress/complete
     */
    @PostMapping("/complete")
    public ResponseEntity<PracticingProgressDto> completeActivity(
            @RequestParam String userId,
            @RequestParam String activityType,
            @RequestParam Long activityId,
            @RequestParam String exerciseType,
            @RequestParam(required = false, defaultValue = "medium") String difficulty) {
        
        PracticingProgressDto progress = practicingProgressService.completeActivity(
                userId, activityType, activityId, exerciseType, difficulty);
        
        if (progress == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(progress);
    }
    
    /**
     * Get progress for a specific activity
     * GET /api/practicing/progress/activity
     */
    @GetMapping("/activity")
    public ResponseEntity<PracticingProgressDto> getActivityProgress(
            @RequestParam String userId,
            @RequestParam String activityType,
            @RequestParam Long activityId,
            @RequestParam String exerciseType) {
        
        PracticingProgressDto progress = practicingProgressService.getActivityProgress(
                userId, activityType, activityId, exerciseType);
        
        if (progress == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(progress);
    }
    
    /**
     * Get user's practice history for a specific activity type
     * GET /api/practicing/progress/history/{activityType}
     */
    @GetMapping("/history/{activityType}")
    public ResponseEntity<List<PracticingProgressDto>> getUserActivityHistory(
            @RequestParam String userId,
            @PathVariable String activityType) {
        
        List<PracticingProgressDto> history = practicingProgressService.getUserActivityHistory(userId, activityType);
        return ResponseEntity.ok(history);
    }
    
    /**
     * Get all user's practice history
     * GET /api/practicing/progress/history
     */
    @GetMapping("/history")
    public ResponseEntity<List<PracticingProgressDto>> getAllUserHistory(@RequestParam String userId) {
        List<PracticingProgressDto> wordHistory = practicingProgressService.getUserActivityHistory(userId, "word");
        List<PracticingProgressDto> grammarHistory = practicingProgressService.getUserActivityHistory(userId, "grammar");
        List<PracticingProgressDto> sentenceHistory = practicingProgressService.getUserActivityHistory(userId, "sentence");
        List<PracticingProgressDto> videoHistory = practicingProgressService.getUserActivityHistory(userId, "video");
        
        // Combine all histories
        wordHistory.addAll(grammarHistory);
        wordHistory.addAll(sentenceHistory);
        wordHistory.addAll(videoHistory);
        
        // Sort by end time descending
        wordHistory.sort((a, b) -> b.getEndTime().compareTo(a.getEndTime()));
        
        return ResponseEntity.ok(wordHistory);
    }
    
    /**
     * Word exercise specific endpoints
     */
    @PostMapping("/word/start")
    public ResponseEntity<PracticingProgressDto> startWordExercise(
            @RequestParam String userId,
            @RequestParam Long wordId,
            @RequestParam String exerciseType, // multiple_choice, scramble, matching
            @RequestParam(required = false, defaultValue = "medium") String difficulty,
            @RequestParam(required = false, defaultValue = "10") Integer totalQuestions) {
        
        return startActivity(userId, "word", wordId, exerciseType, difficulty, totalQuestions);
    }
    
    @PostMapping("/word/complete")
    public ResponseEntity<PracticingProgressDto> completeWordExercise(
            @RequestParam String userId,
            @RequestParam Long wordId,
            @RequestParam String exerciseType,
            @RequestParam(required = false, defaultValue = "medium") String difficulty) {
        
        return completeActivity(userId, "word", wordId, exerciseType, difficulty);
    }
    
    @PostMapping("/word/answer")
    public ResponseEntity<Void> submitWordAnswer(
            @RequestParam String userId,
            @RequestParam Long wordId,
            @RequestParam String exerciseType,
            @RequestParam Integer questionNumber,
            @RequestParam String questionText,
            @RequestParam String userAnswer,
            @RequestParam String correctAnswer,
            @RequestParam Boolean isCorrect,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false, defaultValue = "0.0") Double timeSpentSeconds) {

        practicingProgressService.submitAnswer(
                userId, "word", wordId, exerciseType, questionNumber,
                questionText, userAnswer, correctAnswer, isCorrect, questionType, timeSpentSeconds);

        return ResponseEntity.ok().build();
    }

    /**
     * Grammar exercise specific endpoints
     */
    @PostMapping("/grammar/start")
    public ResponseEntity<PracticingProgressDto> startGrammarExercise(
            @RequestParam String userId,
            @RequestParam Long grammarId,
            @RequestParam String exerciseType, // fill_blank, multiple_choice
            @RequestParam(required = false, defaultValue = "medium") String difficulty,
            @RequestParam(required = false, defaultValue = "15") Integer totalQuestions) {
        
        return startActivity(userId, "grammar", grammarId, exerciseType, difficulty, totalQuestions);
    }
    
    @PostMapping("/grammar/complete")
    public ResponseEntity<PracticingProgressDto> completeGrammarExercise(
            @RequestParam String userId,
            @RequestParam Long grammarId,
            @RequestParam String exerciseType,
            @RequestParam(required = false, defaultValue = "medium") String difficulty) {
        
        return completeActivity(userId, "grammar", grammarId, exerciseType, difficulty);
    }
    
    @PostMapping("/grammar/answer")
    public ResponseEntity<Void> submitGrammarAnswer(
            @RequestParam String userId,
            @RequestParam Long grammarId,
            @RequestParam String exerciseType,
            @RequestParam Integer questionNumber,
            @RequestParam String questionText,
            @RequestParam String userAnswer,
            @RequestParam String correctAnswer,
            @RequestParam Boolean isCorrect,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false, defaultValue = "0.0") Double timeSpentSeconds) {

        practicingProgressService.submitAnswer(
                userId, "grammar", grammarId, exerciseType, questionNumber,
                questionText, userAnswer, correctAnswer, isCorrect, questionType, timeSpentSeconds);

        return ResponseEntity.ok().build();
    }

    /**
     * Sentence exercise specific endpoints
     */
    @PostMapping("/sentence/start")
    public ResponseEntity<PracticingProgressDto> startSentenceExercise(
            @RequestParam String userId,
            @RequestParam Long sentenceId,
            @RequestParam String exerciseType, // translation, rearrange
            @RequestParam(required = false, defaultValue = "medium") String difficulty,
            @RequestParam(required = false, defaultValue = "8") Integer totalQuestions) {
        
        return startActivity(userId, "sentence", sentenceId, exerciseType, difficulty, totalQuestions);
    }
    
    @PostMapping("/sentence/complete")
    public ResponseEntity<PracticingProgressDto> completeSentenceExercise(
            @RequestParam String userId,
            @RequestParam Long sentenceId,
            @RequestParam String exerciseType,
            @RequestParam(required = false, defaultValue = "medium") String difficulty) {
        
        return completeActivity(userId, "sentence", sentenceId, exerciseType, difficulty);
    }
    
    @PostMapping("/sentence/answer")
    public ResponseEntity<Void> submitSentenceAnswer(
            @RequestParam String userId,
            @RequestParam Long sentenceId,
            @RequestParam String exerciseType,
            @RequestParam Integer questionNumber,
            @RequestParam String questionText,
            @RequestParam String userAnswer,
            @RequestParam String correctAnswer,
            @RequestParam Boolean isCorrect,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false, defaultValue = "0.0") Double timeSpentSeconds) {

        practicingProgressService.submitAnswer(
                userId, "sentence", sentenceId, exerciseType, questionNumber,
                questionText, userAnswer, correctAnswer, isCorrect, questionType, timeSpentSeconds);

        return ResponseEntity.ok().build();
    }

    /**
     * Video exercise specific endpoints
     */
    @PostMapping("/video/start")
    public ResponseEntity<PracticingProgressDto> startVideoExercise(
            @RequestParam String userId,
            @RequestParam Long videoId,
            @RequestParam String exerciseType, // comprehension, vocabulary
            @RequestParam(required = false, defaultValue = "medium") String difficulty,
            @RequestParam(required = false, defaultValue = "12") Integer totalQuestions) {
        
        return startActivity(userId, "video", videoId, exerciseType, difficulty, totalQuestions);
    }
    
    @PostMapping("/video/complete")
    public ResponseEntity<PracticingProgressDto> completeVideoExercise(
            @RequestParam String userId,
            @RequestParam Long videoId,
            @RequestParam String exerciseType,
            @RequestParam(required = false, defaultValue = "medium") String difficulty) {
        
        return completeActivity(userId, "video", videoId, exerciseType, difficulty);
    }
    
    @PostMapping("/video/answer")
    public ResponseEntity<Void> submitVideoAnswer(
            @RequestParam String userId,
            @RequestParam Long videoId,
            @RequestParam String exerciseType,
            @RequestParam Integer questionNumber,
            @RequestParam String questionText,
            @RequestParam String userAnswer,
            @RequestParam String correctAnswer,
            @RequestParam Boolean isCorrect,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false, defaultValue = "0.0") Double timeSpentSeconds) {

        practicingProgressService.submitAnswer(
                userId, "video", videoId, exerciseType, questionNumber,
                questionText, userAnswer, correctAnswer, isCorrect, questionType, timeSpentSeconds);

        return ResponseEntity.ok().build();
    }
    
    /**
     * Mark activity as completed and send message to RabbitMQ
     * POST /api/practicing/progress/completed-activity
     * 
     * Request Body:
     * {
     *   "userId": "user123",
     *   "activityType": "word",
     *   "activityId": 456,
     *   "exerciseType": "multiple_choice"
     * }
     */
    @PostMapping("/completed-activity")
    public ResponseEntity<PracticingProgressDto> completedActivity(
             @RequestBody CompletedActivityRequest request) {
        
        PracticingProgressDto progress = practicingProgressService.markActivityCompleted(
                request.getUserId(),
                request.getActivityType(),
                request.getActivityId(),
                request.getExerciseType()
        );
        
        return ResponseEntity.ok(progress);
    }
}