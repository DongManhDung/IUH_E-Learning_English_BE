package com.fit.praticingservice.service.progress;

import com.fit.praticingservice.dto.progress.PracticingProgressDto;
import com.fit.praticingservice.dto.progress.UserPracticeAnswerDto;
import com.fit.praticingservice.entity.progress.UserPracticeAnswer;
import com.fit.praticingservice.repository.progress.UserPracticeAnswerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PracticingProgressService {
    
    private final UserPracticeAnswerRepository userPracticeAnswerRepository;
    private final MessageProducer messageProducer;
    // completes Activity.
    
    /**
     * Start a new practicing activity
     */
    public PracticingProgressDto startActivity(String userId, String activityType, Long activityId,
                                              String exerciseType, String difficulty, Integer totalQuestions) {
        PracticingProgressDto progressDto = new PracticingProgressDto(
                userId, activityType, activityId, exerciseType, difficulty, totalQuestions
        );
        
        // Send start message to progress tracking service
        messageProducer.sendActivityStartMessage(progressDto);
        
        log.info("Started practicing activity for user: {} - Activity: {} {} - Exercise: {}", 
                userId, activityType, activityId, exerciseType);
        
        return progressDto;
    }
    
    /**
     * Submit an answer for a question
     */
    public void submitAnswer(String userId, String activityType, Long activityId, String exerciseType,
                           Integer questionNumber, String questionText, String userAnswer, 
                           String correctAnswer, Boolean isCorrect, String questionType,
                           Double timeSpentSeconds) {
        
        UserPracticeAnswer answer = new UserPracticeAnswer();
        answer.setUserId(userId);
        answer.setActivityType(activityType);
        answer.setActivityId(activityId);
        answer.setExerciseType(exerciseType);
        answer.setQuestionNumber(questionNumber);
        answer.setQuestionText(questionText);
        answer.setUserAnswer(userAnswer);
        answer.setCorrectAnswer(correctAnswer);
        answer.setIsCorrect(isCorrect);
        answer.setQuestionType(questionType);
        answer.setTimeSpentSeconds(timeSpentSeconds);
        
        userPracticeAnswerRepository.save(answer);
        
        log.info("Submitted answer for user: {} - Activity: {} {} - Question: {} - Correct: {}", 
                userId, activityType, activityId, questionNumber, isCorrect);
    }
    
    /**
     * Complete a practicing activity
     */
    public PracticingProgressDto completeActivity(String userId, String activityType, Long activityId,
                                                 String exerciseType, String difficulty) {
        // Get all answers for this activity
        List<UserPracticeAnswer> answers = userPracticeAnswerRepository
                .findByUserIdAndActivityTypeAndActivityIdAndExerciseTypeOrderByQuestionNumber(
                        userId, activityType, activityId, exerciseType
                );
        
        if (answers.isEmpty()) {
            log.warn("No answers found for activity completion - User: {} - Activity: {} {}", 
                    userId, activityType, activityId);
            return null;
        }
        
        // Create progress DTO
        PracticingProgressDto progressDto = new PracticingProgressDto();
        progressDto.setUserId(userId);
        progressDto.setActivityType(activityType);
        progressDto.setActivityId(activityId);
        progressDto.setExerciseType(exerciseType);
        progressDto.setDifficulty(difficulty);
        progressDto.setEndTime(LocalDateTime.now());
        
        // Calculate metrics from answers
        int totalQuestions = answers.size();
        int correctAnswers = (int) answers.stream().filter(UserPracticeAnswer::getIsCorrect).count();
        
        progressDto.setTotalQuestions(totalQuestions);
        progressDto.setCorrectAnswers(correctAnswers);
        
        // Get start time from first answer
        progressDto.setStartTime(answers.get(0).getAnsweredAt());
        
        // Convert answers to DTOs
        List<UserPracticeAnswerDto> answerDtos = answers.stream()
                .map(this::convertToAnswerDto)
                .collect(Collectors.toList());
        progressDto.setAnswers(answerDtos);
        
        // Calculate metrics
        progressDto.calculateMetrics();
        
        // Send completion message
        messageProducer.sendActivityCompletionMessage(progressDto);
        
        log.info("Completed practicing activity for user: {} - Activity: {} {} - Accuracy: {}%", 
                userId, activityType, activityId, progressDto.getAccuracy());
        
        return progressDto;
    }
    
    /**
     * Get progress for a specific activity
     */
    public PracticingProgressDto getActivityProgress(String userId, String activityType, Long activityId, String exerciseType) {
        List<UserPracticeAnswer> answers = userPracticeAnswerRepository
                .findByUserIdAndActivityTypeAndActivityIdAndExerciseTypeOrderByQuestionNumber(
                        userId, activityType, activityId, exerciseType
                );
        
        if (answers.isEmpty()) {
            return null;
        }
        
        PracticingProgressDto progressDto = new PracticingProgressDto();
        progressDto.setUserId(userId);
        progressDto.setActivityType(activityType);
        progressDto.setActivityId(activityId);
        progressDto.setExerciseType(exerciseType);
        
        // Calculate metrics
        int totalQuestions = answers.size();
        int correctAnswers = (int) answers.stream().filter(UserPracticeAnswer::getIsCorrect).count();
        
        progressDto.setTotalQuestions(totalQuestions);
        progressDto.setCorrectAnswers(correctAnswers);
        progressDto.setStartTime(answers.get(0).getAnsweredAt());
        progressDto.setEndTime(answers.get(answers.size() - 1).getAnsweredAt());
        
        // Convert answers to DTOs
        List<UserPracticeAnswerDto> answerDtos = answers.stream()
                .map(this::convertToAnswerDto)
                .collect(Collectors.toList());
        progressDto.setAnswers(answerDtos);
        
        progressDto.calculateMetrics();
        
        return progressDto;
    }
    
    /**
     * Get user's practice history for a specific activity type
     */
    public List<PracticingProgressDto> getUserActivityHistory(String userId, String activityType) {
        List<UserPracticeAnswer> allAnswers = userPracticeAnswerRepository
                .findByUserIdAndActivityTypeOrderByAnsweredAtDesc(userId, activityType);
        
        // Group by activity and exercise type
        return allAnswers.stream()
                .collect(Collectors.groupingBy(answer -> 
                        answer.getActivityId() + "_" + answer.getExerciseType()))
                .values().stream()
                .map(answerGroup -> {
                    PracticingProgressDto dto = new PracticingProgressDto();
                    UserPracticeAnswer firstAnswer = answerGroup.get(0);
                    
                    dto.setUserId(userId);
                    dto.setActivityType(firstAnswer.getActivityType());
                    dto.setActivityId(firstAnswer.getActivityId());
                    dto.setExerciseType(firstAnswer.getExerciseType());
                    dto.setTotalQuestions(answerGroup.size());
                    dto.setCorrectAnswers((int) answerGroup.stream().filter(UserPracticeAnswer::getIsCorrect).count());
                    dto.setStartTime(answerGroup.stream().map(UserPracticeAnswer::getAnsweredAt).min(LocalDateTime::compareTo).orElse(null));
                    dto.setEndTime(answerGroup.stream().map(UserPracticeAnswer::getAnsweredAt).max(LocalDateTime::compareTo).orElse(null));
                    dto.setIsCompleted(true);
                    
                    List<UserPracticeAnswerDto> answerDtos = answerGroup.stream()
                            .map(this::convertToAnswerDto)
                            .collect(Collectors.toList());
                    dto.setAnswers(answerDtos);
                    
                    dto.calculateMetrics();
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Mark activity as completed and send message to RabbitMQ
     */
    public PracticingProgressDto markActivityCompleted(String userId, String activityType, 
                                                       Long activityId, String exerciseType) {
        // Create progress DTO with minimal data
        PracticingProgressDto progressDto = new PracticingProgressDto();
        progressDto.setUserId(userId);
        progressDto.setActivityType(activityType);
        progressDto.setActivityId(activityId);
        progressDto.setExerciseType(exerciseType);
        
        // Set default values for required fields
        progressDto.setStartTime(LocalDateTime.now());
        progressDto.setEndTime(LocalDateTime.now());
        progressDto.setTotalQuestions(0);
        progressDto.setCorrectAnswers(0);
        progressDto.setAccuracy(0.0);
        progressDto.setCompletionPercentage(0);
        progressDto.setTimeSpentSeconds(0L);
        progressDto.setDifficulty(null);
        progressDto.setAnswers(null);
        progressDto.setIsCompleted(true);
        
        // Send completion message to RabbitMQ
        messageProducer.sendActivityCompletionMessage(progressDto);
        
        log.info("Marked activity as completed for user: {} - Activity: {} {} - Exercise: {}", 
                userId, activityType, activityId, exerciseType);
        
        return progressDto;
    }
    
    private UserPracticeAnswerDto convertToAnswerDto(UserPracticeAnswer answer) {
        UserPracticeAnswerDto dto = new UserPracticeAnswerDto();
        dto.setQuestionNumber(answer.getQuestionNumber());
        dto.setQuestionText(answer.getQuestionText());
        dto.setUserAnswer(answer.getUserAnswer());
        dto.setCorrectAnswer(answer.getCorrectAnswer());
        dto.setIsCorrect(answer.getIsCorrect());
        dto.setQuestionType(answer.getQuestionType());
        dto.setTimeSpentSeconds(answer.getTimeSpentSeconds());
        return dto;
    }
}