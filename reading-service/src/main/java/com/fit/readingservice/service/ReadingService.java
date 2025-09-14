package com.fit.readingservice.service;

import com.fit.readingservice.dto.ReadingProgressDto;
import com.fit.readingservice.dto.UserAnswer;
import com.fit.readingservice.entity.Section;
import com.fit.readingservice.entity.Item;
import com.fit.readingservice.entity.Question;
import com.fit.readingservice.repository.ItemRepository;
import com.fit.readingservice.repository.QuestionRepository;
import com.fit.readingservice.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReadingService {
    
    private final SectionRepository sectionRepository;
    private final MessageProducer messageProducer;
    private final ItemRepository itemRepository;
    private final QuestionRepository questionRepository;
    
    /**
     * Bắt đầu một section reading với itemId cụ thể
     */
    public Section startSection(Long userId, Long sectionId, Long itemId) {
        log.info("User {} starting section {} with item {}", userId, sectionId, itemId);
        
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found with id: " + sectionId));
        
        // Validate itemId thuộc về section này (nếu có items)
        if (section.getItems() != null && !section.getItems().isEmpty()) {
            section.getItems().stream()
                    .filter(i -> i.getId().equals(itemId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Item " + itemId + " not found in section " + sectionId));
            
            log.info("Found item {} in section {}", itemId, sectionId);
        }
        
        // Gửi message bắt đầu section với itemId
        messageProducer.sendSectionStarted(
            userId, 
            sectionId,
            itemId, // ✅ Thêm itemId
            section.getSectionTitle().name(), 
            section.getType().name()
        );
        
        log.info("Section {} with item {} started for user {}", sectionId, itemId, userId);
        return section;
    }
    
    /**
     * Bắt đầu một section reading (backward compatibility - auto select first item)
     */
    public Section startSection(Long userId, Long sectionId) {
        log.info("User {} starting section {} (auto-select first item)", userId, sectionId);
        
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found with id: " + sectionId));
        
        // Tự động chọn item đầu tiên nếu có items
        Long itemId = null;
        if (section.getItems() != null && !section.getItems().isEmpty()) {
            itemId = section.getItems().get(0).getId();
            log.info("Auto-selected first item: {}", itemId);
        }
        
        // Gửi message với itemId (có thể null)
        messageProducer.sendSectionStarted(
            userId, 
            sectionId,
            itemId, // ✅ itemId hoặc null
            section.getSectionTitle().name(), 
            section.getType().name()
        );
        
        log.info("Section {} started for user {}", sectionId, userId);
        return section;
    }
    
    /**
     * Hoàn thành một section reading với itemId cụ thể
     */
    public ReadingProgressDto completeSection(Long userId, Long sectionId, Long itemId, List<UserAnswer> userAnswers) {
        log.info("User {} completing section {} item {} with {} answers", userId, sectionId, itemId, userAnswers.size());
        
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found with id: " + sectionId));
        
        // Validate và lấy item
        Item item = null;
        if (section.getItems() != null && !section.getItems().isEmpty() && itemId != null) {
            item = section.getItems().stream()
                    .filter(i -> i.getId().equals(itemId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Item " + itemId + " not found in section " + sectionId));
            
            log.info("Found item: {} - {}", item.getId());
        }
        
        // ✅ Validate questionIds trong userAnswers có tồn tại trong item/section không
        if (item != null && item.getQuestions() != null) {
            // Kiểm tra với questions trong item cụ thể
            validateQuestionIds(userAnswers, item.getQuestions(), "item " + itemId);
        }
        
        log.info("✅ All questionIds validated successfully");
        
        // Tính toán kết quả dựa trên item hoặc section
        int totalQuestions = item != null ? getTotalQuestionsForItem(item) : getTotalQuestions(section);
        int correctAnswers = item != null ? calculateCorrectAnswersForItem(userAnswers, item) : calculateCorrectAnswers(userAnswers);
        double accuracy = totalQuestions > 0 ? (double) correctAnswers / totalQuestions * 100 : 0.0;
        long timeSpentSeconds = calculateTimeSpent();
        
        // Tạo progress data với itemId
        ReadingProgressDto progressData = ReadingProgressDto.builder()
                .userId(userId)
                .testId(1L) // Default test ID
                .sectionId(sectionId)
                .itemId(itemId) // ✅ Thêm itemId
                .questionId(null) // ✅ Thêm questionId (null for section/item completion)
                .sectionType(section.getType().name())
                .startTime(LocalDateTime.now().minusSeconds(timeSpentSeconds)) // Tính ngược từ thời gian hiện tại
                .endTime(LocalDateTime.now())
                .totalQuestions(totalQuestions)
                .correctAnswers(correctAnswers)
                .accuracy(accuracy)
                .completionPercentage(100)
                .timeSpentSeconds(timeSpentSeconds)
                .isCompleted(true)
                .answers(item != null ? convertToUserAnswerDtoWithItem(userAnswers, item) : convertToUserAnswerDto(userAnswers)) // Convert UserAnswer to UserAnswerDto
                .build();
        
        // Gửi message hoàn thành section
        messageProducer.sendSectionCompleted(progressData);
        
        log.info("Section {} item {} completed by user {} with accuracy: {}%", sectionId, itemId, userId, accuracy);
        return progressData;
    }
    
    /**
     * Hoàn thành một section reading (backward compatibility - auto select first item)
     */
    public ReadingProgressDto completeSection(Long userId, Long sectionId, List<UserAnswer> userAnswers) {
        log.info("User {} completing section {} with {} answers (auto-select first item)", userId, sectionId, userAnswers.size());
        
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found with id: " + sectionId));
        
        // Tự động chọn item đầu tiên nếu có
        Long itemId = null;
        if (section.getItems() != null && !section.getItems().isEmpty()) {
            itemId = section.getItems().get(0).getId();
            log.info("Auto-selected first item: {}", itemId);
        }
        
        return completeSection(userId, sectionId, itemId, userAnswers);
    }
    
    /**
     * Tính tổng số câu hỏi trong section
     */
    private int getTotalQuestions(Section section) {
        return section.getItems().stream()
                .mapToInt(item -> item.getQuestions().size())
                .sum();
    }
    
    /**
     * Tính tổng số câu hỏi trong một item cụ thể
     */
    private int getTotalQuestionsForItem(Item item) {
        if (item.getQuestions() != null) {
            return item.getQuestions().size();
        }
        return 0;
    }
    
    /**
     * Tính số câu trả lời đúng cho item cụ thể
     */
    private int calculateCorrectAnswersForItem(List<UserAnswer> userAnswers, Item item) {
        int correctCount = 0;
        
        for (UserAnswer userAnswer : userAnswers) {
            try {
                // ✅ Lấy question theo ID từ item
                Question question = questionRepository.findQuestionByIdAndItemId(userAnswer.getQuestionId(), item.getId());
                
                // ✅ So sánh đáp án
                if (question.getCorrectAnswer().equals(userAnswer.getSelectedAnswer())) {
                    correctCount++;
                    log.debug("✅ Question {}: User answer '{}' is CORRECT", 
                        userAnswer.getQuestionId(), userAnswer.getSelectedAnswer());
                } else {
                    log.debug("❌ Question {}: User answer '{}' is WRONG (correct: '{}')", 
                        userAnswer.getQuestionId(), 
                        userAnswer.getSelectedAnswer(), 
                        question.getCorrectAnswer());
                }
                
            } catch (Exception e) {
                log.error("❌ Error processing question {}: {}", userAnswer.getQuestionId(), e.getMessage());
                // Continue với question tiếp theo thay vì fail toàn bộ
            }
        }
        
        log.info("📊 Calculated correct answers: {}/{} for item {}", correctCount, userAnswers.size(), item.getId());
        return correctCount;
    }
    
    /**
     * Tính số câu trả lời đúng (backward compatibility)
     */
    private int calculateCorrectAnswers(List<UserAnswer> userAnswers) {
        return (int) userAnswers.stream()
                .filter(UserAnswer::isCorrect)
                .count();
    }
    
    /**
     * Convert UserAnswer to UserAnswerDto với thông tin từ item
     */
    private List<com.fit.readingservice.dto.UserAnswerDto> convertToUserAnswerDtoWithItem(List<UserAnswer> userAnswers, Item item) {
        List<com.fit.readingservice.dto.UserAnswerDto> result = new java.util.ArrayList<>();
        
        for (UserAnswer answer : userAnswers) {
            try {
                // ✅ Lấy question theo ID từ item
                Question question = questionRepository.findQuestionByIdAndItemId(answer.getQuestionId(), item.getId());
                String correctAnswer = question.getCorrectAnswer();
                boolean isCorrect = correctAnswer.equals(answer.getSelectedAnswer());
                
                com.fit.readingservice.dto.UserAnswerDto dto = new com.fit.readingservice.dto.UserAnswerDto(
                    answer.getQuestionId().intValue(),
                    answer.getSelectedAnswer(),
                    correctAnswer,
                    isCorrect
                );
                
                result.add(dto);
                
                log.debug("✅ Converted answer for question {}: {} -> {}", 
                    answer.getQuestionId(), answer.getSelectedAnswer(), isCorrect ? "CORRECT" : "WRONG");
                    
            } catch (Exception e) {
                log.error("❌ Error converting answer for question {}: {}", answer.getQuestionId(), e.getMessage());
                
                // ✅ Tạo fallback DTO với thông tin có sẵn
                com.fit.readingservice.dto.UserAnswerDto fallbackDto = new com.fit.readingservice.dto.UserAnswerDto(
                    answer.getQuestionId().intValue(),
                    answer.getSelectedAnswer(),
                    "UNKNOWN", // correctAnswer không biết
                    false // isCorrect = false khi có lỗi
                );
                
                result.add(fallbackDto);
            }
        }
        
        log.info("📊 Converted {}/{} user answers to DTOs for item {}", 
            result.size(), userAnswers.size(), item.getId());
            
        return result;
    }
    

    /**
     * Tính thời gian làm bài (giả lập - thực tế cần track thời gian thực)
     */
    private long calculateTimeSpent() {
        // Thực tế bạn cần lưu startTime khi bắt đầu section và tính diff với thời gian hiện tại
        // Hiện tại return giá trị mặc định
        return 1800L; // 30 phút
    }
    
    /**
     * Convert UserAnswer to UserAnswerDto
     */
    private List<com.fit.readingservice.dto.UserAnswerDto> convertToUserAnswerDto(List<UserAnswer> userAnswers) {
        return userAnswers.stream()
                .map(answer -> new com.fit.readingservice.dto.UserAnswerDto(
                    answer.getQuestionId().intValue(), // questionNumber
                    answer.getSelectedAnswer(), // userAnswer
                    answer.getCorrectAnswer(), // correctAnswer - cần implement
                    answer.isCorrect() // isCorrect
                ))
                .collect(java.util.stream.Collectors.toList());
    }
    

    
    /**
     * Validate questionIds trong userAnswers có tồn tại trong questions không
     */
    private void validateQuestionIds(List<UserAnswer> userAnswers, List<Question> questions, String context) {
        if (userAnswers == null || userAnswers.isEmpty()) {
            log.warn("⚠️ No user answers provided for {}", context);
            return;
        }
        
        if (questions == null || questions.isEmpty()) {
            log.warn("⚠️ No questions found in {}", context);
            return;
        }
        
        // Lấy danh sách questionIds có sẵn
        List<Long> availableQuestionIds = questions.stream()
                .map(Question::getId)
                .collect(java.util.stream.Collectors.toList());
        
        log.info("📋 Available questionIds in {}: {}", context, availableQuestionIds);
        
        // Kiểm tra từng userAnswer
        for (UserAnswer userAnswer : userAnswers) {
            Long questionId = userAnswer.getQuestionId();
            
            if (questionId == null) {
                throw new RuntimeException("QuestionId cannot be null in user answer");
            }
            
            if (!availableQuestionIds.contains(questionId)) {
                throw new RuntimeException(
                    String.format("QuestionId %d not found in %s. Available questionIds: %s", 
                                questionId, context, availableQuestionIds)
                );
            }
            
            log.debug("✅ QuestionId {} validated successfully", questionId);
        }
        
        log.info("✅ All {} questionIds validated against {}", userAnswers.size(), context);
    }
    


    /**
     * Bắt đầu section với questionId cụ thể - trả về chỉ question được chọn
     */
    public Question startSectionWithQuestion(Long userId, Long sectionId, Long itemId, Long questionId) {
        log.info("Starting section {} item {} question {} for user {}", sectionId, itemId, questionId, userId);
        
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found with id: " + sectionId));
        
        Question selectedQuestion = questionRepository.findQuestionByIdAndItemId(questionId, itemId);
        

        
        // Gửi message bắt đầu với questionId
        messageProducer.sendSectionStartedWithQuestion(userId, sectionId, itemId, questionId, 
            section.getSectionTitle().name(), section.getType().name());
        
        log.info("Section {} item {} question {} started for user {}", sectionId, itemId, questionId, userId);
        
        // ✅ Trả về chỉ question cụ thể thay vì toàn bộ section
        return selectedQuestion;
    }
    
    /**
     * Hoàn thành section với questionId cụ thể
     */
    public ReadingProgressDto completeSectionWithQuestion(Long userId, Long sectionId, Long itemId, 
                                                          Long questionId, List<UserAnswer> userAnswers) {
        log.info("Completing section {} item {} question {} for user {}", sectionId, itemId, questionId, userId);
        
        // Validate inputs
        if (userAnswers == null || userAnswers.isEmpty()) {
            throw new RuntimeException("User answers cannot be empty");
        }
        
        Section section = sectionRepository.findById(sectionId)
                  .orElseThrow(() -> new RuntimeException("Section not found with id " + sectionId));;
        Item item = null;
        
        if (section.getItems() != null && !section.getItems().isEmpty() && itemId != null) {
            item = section.getItems().stream()
                    .filter(i -> i.getId().equals(itemId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Item " + itemId + " not found in section " + sectionId));
        }
        // Calculate results
        int totalQuestions = item != null ? getTotalQuestionsForItem(item) : getTotalQuestions(section);
        int correctAnswers = item != null ? calculateCorrectAnswersForItem(userAnswers, item) : calculateCorrectAnswers(userAnswers);
        double accuracy = totalQuestions > 0 ? (double) correctAnswers / totalQuestions * 100 : 0.0;
        long timeSpentSeconds = calculateTimeSpent();
        
        // Create progress data with questionId
        ReadingProgressDto progressData = ReadingProgressDto.builder()
                .userId(userId)
                .testId(1L)
                .sectionId(sectionId)
                .itemId(itemId)
                .questionId(questionId) // ✅ Set specific questionId
                .sectionType(section.getType().name())
                .startTime(LocalDateTime.now().minusSeconds(timeSpentSeconds))
                .endTime(LocalDateTime.now())
                .totalQuestions(totalQuestions)
                .correctAnswers(correctAnswers)
                .accuracy(accuracy)
                .completionPercentage(100)
                .timeSpentSeconds(timeSpentSeconds)
                .isCompleted(true)
                .status("COMPLETED")
                .answers(item != null ? convertToUserAnswerDtoWithItem(userAnswers,item) : convertToUserAnswerDto(userAnswers))
                .build();
        
        // Send completion message with questionId
        messageProducer.sendSectionCompleted(progressData);
        
        log.info("Section {} item {} question {} completed by user {} with accuracy: {}%", 
                sectionId, itemId, questionId, userId, accuracy);
        return progressData;
    }

}