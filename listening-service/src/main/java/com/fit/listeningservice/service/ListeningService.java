package com.fit.listeningservice.service;

import com.fit.listeningservice.dto.IncorrectQuestionDTO;
import com.fit.listeningservice.dto.ListeningProgressDto;
import com.fit.listeningservice.dto.ListeningToeicProgressDTO;
import com.fit.listeningservice.dto.UserAnswer;
import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.entity.Question;
import com.fit.listeningservice.repository.ConversationRepository;
import com.fit.listeningservice.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ListeningService {

    private final ConversationRepository conversationRepository;
    private final TestRepository testRepository;
    private final MessageProducer messageProducer;
    //    Bắt đầu part trong reading
    public ListeningToeicProgressDTO startPartToeic(String userId, String partName, Integer totalQuestions){

        log.info("User {} starting section {} with item {}", userId, partName);
        ListeningToeicProgressDTO progressToeicDTO=ListeningToeicProgressDTO.builder()
                .userId(userId)
                .partName(partName)
                .totalQuestions(totalQuestions)
                .startTime(LocalDateTime.now())
                .status("START")
                .wrongCount(0)
                .timeSpent(0L)
                .completionPercentage(0)
                .correctAnswers(0)
                .build();
        messageProducer.sendListeningToeicProgress(progressToeicDTO);
        return progressToeicDTO;
    }

    //    Hoàn thành part trong reading
    public ListeningToeicProgressDTO completePartToeic(
            String userId, String partName, Integer totalQuestions,
            List<IncorrectQuestionDTO> incorrectQuestions,Long timeSpent
    ) {
        log.info("User {} completed section {} with item {}", userId, partName);

        // Đảm bảo danh sách câu sai không null
        List<IncorrectQuestionDTO> incorrects =
                (incorrectQuestions != null) ? incorrectQuestions : new ArrayList<>();

        // Tính số câu sai và đúng
        int wrongCount = incorrects.size();
        int correctCount = (totalQuestions != null) ? totalQuestions - wrongCount : 0;
        if (correctCount < 0) correctCount = 0; // tránh âm nếu dữ liệu không hợp lệ

        // Tính phần trăm hoàn thành
        int completionPercentage = 0;
        if (totalQuestions != null && totalQuestions > 0) {
            completionPercentage = (int) Math.round(((double) (correctCount ) / totalQuestions) * 100);
        }

        // Xây DTO
        ListeningToeicProgressDTO progressToeicDTO = ListeningToeicProgressDTO.builder()
                .userId(userId)
                .partName(partName)
                .totalQuestions(totalQuestions)
                .correctAnswers(correctCount)
                .incorrectQuestions(incorrects)
                .wrongCount(wrongCount)
                .completionPercentage(completionPercentage)
                .timeSpent(timeSpent)
                .status("COMPLETED")
                .completedAt(LocalDateTime.now())
                .build();

        // Cập nhật lại chỉ số thống kê (nếu có thay đổi sau khi gán)
        progressToeicDTO.recomputeStats();
        messageProducer.sendListeningToeicProgress(progressToeicDTO);
        log.info("User {}: correct={}, wrong={}, completion={}%",
                userId, correctCount, wrongCount, completionPercentage);

        return progressToeicDTO;
    }
    /**
     * Bắt đầu một conversation listening
     */
    public Conversation startConversation(String userId, Long conversationId) {
        log.info("User {} starting conversation {}", userId, conversationId);

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found with id: " + conversationId));

        
        // Gửi message bắt đầu conversation
        messageProducer.sendConversationStarted(
            userId, 
            conversationId, 
            conversation.getTest().getId(),
            conversation.getTest().getPartContainer().getPart()
        );
        
        log.info("Conversation {} started for user {}", conversationId, userId);
        return conversation;
    }
    
    /**
     * Hoàn thành một conversation với câu trả lời của user
     */
    public ListeningProgressDto completeConversation(String userId, Long conversationId, List<UserAnswer> userAnswers, String transcript) {
        log.info("User {} completing conversation {} with {} answers", userId, conversationId, userAnswers.size());
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found with id: " + conversationId));
        
        // Tính toán kết quả
        int totalQuestions = conversation.getQuestions().size();
        int correctAnswers = calculateCorrectAnswers(userAnswers);
        double score = totalQuestions > 0 ? (double) correctAnswers / totalQuestions * 100 : 0.0;
        double accuracyPercent = score;
        long timeSpent = calculateTimeSpent(); // Implement method này
        
        // Tạo progress data
        ListeningProgressDto progressData = ListeningProgressDto.builder()
                .userId(userId)
                .conversationId(conversationId)
                .testId(conversation.getTest().getId())
                .partName(conversation.getTest().getPartContainer().getPart())
                .testTitle(conversation.getTest().getTestTitle())
                .score(score)
                .totalQuestions(totalQuestions)
                .correctAnswers(correctAnswers)
                .accuracyPercent(accuracyPercent)
                .timeSpent(timeSpent)
                .transcript(transcript)
                .status("COMPLETED")
                .completedAt(LocalDateTime.now())
                .build();
        
        // Gửi message hoàn thành conversation
        messageProducer.sendConversationCompleted(progressData);
        
        log.info("Conversation {} completed by user {} with score: {}", conversationId, userId, score);
        return progressData;
    }
    
    /**
     * Bắt đầu một test listening
     */
    public Test startTest(String userId, Long testId) {
        log.info("User {} starting test {}", userId, testId);
        
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found with id: " + testId));
        
        // Gửi message bắt đầu test
        messageProducer.sendTestStarted(
            userId, 
            testId, 
            test.getTestTitle(),
            test.getPartContainer().getPart()
        );
        
        log.info("Test {} started for user {}", testId, userId);
        return test;
    }
    
    /**
     * Hoàn thành một test với kết quả từ tất cả conversations
     */
    public ListeningProgressDto completeTest(String userId, Long testId, List<ListeningProgressDto> conversationResults) {
        log.info("User {} completing test {} with {} conversation results", userId, testId, conversationResults.size());
        
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found with id: " + testId));
        
        // Tính toán kết quả tổng hợp từ tất cả conversations
        int totalQuestions = conversationResults.stream()
                .mapToInt(result -> result.getTotalQuestions() != null ? result.getTotalQuestions() : 0)
                .sum();
        int totalCorrectAnswers = conversationResults.stream()
                .mapToInt(result -> result.getCorrectAnswers() != null ? result.getCorrectAnswers() : 0)
                .sum();
        double averageScore = conversationResults.stream()
                .filter(result -> result.getScore() != null)
                .mapToDouble(ListeningProgressDto::getScore)
                .average()
                .orElse(0.0);
        long totalTimeSpent = conversationResults.stream()
                .mapToLong(result -> result.getTimeSpent() != null ? result.getTimeSpent() : 0L)
                .sum();
        
        // Tạo progress data cho test
        ListeningProgressDto progressData = ListeningProgressDto.builder()
                .userId(userId)
                .testId(testId)
                .testTitle(test.getTestTitle())
                .partName(test.getPartContainer().getPart())
                .score(averageScore)
                .totalQuestions(totalQuestions)
                .correctAnswers(totalCorrectAnswers)
                .accuracyPercent(averageScore)
                .timeSpent(totalTimeSpent)
                .status("COMPLETED")
                .completedAt(LocalDateTime.now())
                .build();
        
        // Gửi message hoàn thành test
        messageProducer.sendTestCompleted(progressData);
        
        log.info("Test {} completed by user {} with average score: {}", testId, userId, averageScore);
        return progressData;
    }
    
    /**
     * Tính số câu trả lời đúng
     */
    private int calculateCorrectAnswers(List<UserAnswer> userAnswers) {
        return (int) userAnswers.stream()
                .filter(UserAnswer::isCorrect)
                .count();
    }
    
    /**
     * Tính thời gian làm bài (giả lập - thực tế cần track thời gian thực)
     */
    private long calculateTimeSpent() {
        // Thực tế bạn cần lưu startTime khi bắt đầu conversation và tính diff với thời gian hiện tại
        // Hiện tại return giá trị mặc định
        return 1200L; // 20 phút
    }
    
    /**
     * Lấy conversation theo ID
     */
    public Conversation getConversationById(Long conversationId) {
        return conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found with id: " + conversationId));
    }
    
    /**
     * Lấy test theo ID
     */
    public Test getTestById(Long testId) {
        return testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found with id: " + testId));
    }
    
    /**
     * Lấy tất cả conversations theo testId
     */
    public List<Conversation> getConversationsByTestId(Long testId) {
        return conversationRepository.findByTestId(testId);
    }
    
    /**
     * Lấy tất cả tests
     */
    public List<Test> getAllTests() {
        return testRepository.findAll();
    }
}