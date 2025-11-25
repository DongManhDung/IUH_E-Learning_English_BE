package com.fit.speakingservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.speakingservice.constant.QuestionType;
import com.fit.speakingservice.entity.ToeicSpeaking;
import com.fit.speakingservice.repository.ToeicSpeakingRepository;
import com.fit.speakingservice.service.component.AssemblyAIClient;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class ToeicSpeakingService {
    private final ToeicSpeakingRepository toeicSpeakingRepository;
    private final OpenAIService openAIService;
    private final AssemblyAIClient assemblyAIClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Tạo các phương thức CRUD cơ bản
    public List<ToeicSpeaking> getAll() {
        return toeicSpeakingRepository.findAll();
    }

    // Phương thức lấy tất cả TOEIC speaking với phân trang
    public Page<ToeicSpeaking> getAllWithPagination(Pageable pageable) {
        return toeicSpeakingRepository.findAll(pageable);
    }

    public ToeicSpeaking getById(Long id) {
        return toeicSpeakingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ToeicSpeaking not found with id: " + id));
    }

    public ToeicSpeaking create(ToeicSpeaking speaking) {
        return toeicSpeakingRepository.save(speaking);
    }

    public ToeicSpeaking update(Long id, ToeicSpeaking updated) {
        ToeicSpeaking existing = getById(id);
        existing.setQuestionType(updated.getQuestionType());
        existing.setQuestionContent(updated.getQuestionContent());
        existing.setImageUrl(updated.getImageUrl());
        existing.setQuestionLevel(updated.getQuestionLevel());
        existing.setResponseTime(updated.getResponseTime());
        return toeicSpeakingRepository.save(existing);
    }

    public void delete(Long id) {
        if (!toeicSpeakingRepository.existsById(id)) {
            throw new RuntimeException("ToeicSpeaking not found with id: " + id);
        }
        toeicSpeakingRepository.deleteById(id);
    }

    // Phương thức lấy ngẫu nhiên một câu hỏi theo QuestionType
    public ToeicSpeaking getRandomByType(QuestionType questionType) {
        List<ToeicSpeaking> list = toeicSpeakingRepository.findByQuestionType(questionType);
        if (list.isEmpty()) {
            throw new RuntimeException("No questions found for type: " + questionType);
        }
        Random random = new Random();
        return list.get(random.nextInt(list.size()));
    }

    // Phương thức lọc TOEIC speaking theo QuestionType với phân trang
    public Page<ToeicSpeaking> getByQuestionTypeWithPagination(QuestionType questionType, Pageable pageable) {
        return toeicSpeakingRepository.findByQuestionType(questionType, pageable);
    }

    // Phương thức tìm kiếm theo keyword trong questionContent với phân trang
    public Page<ToeicSpeaking> searchByKeyword(String keyword, Pageable pageable) {
        return toeicSpeakingRepository.findByQuestionContentContainingIgnoreCase(keyword, pageable);
    }

    // Phương thức tìm kiếm theo keyword và QuestionType với phân trang
    public Page<ToeicSpeaking> searchByKeywordAndType(String keyword, QuestionType questionType, Pageable pageable) {
        return toeicSpeakingRepository.findByQuestionContentContainingIgnoreCaseAndQuestionType(keyword, questionType, pageable);
    }

    // Phương thức lọc TOEIC speaking theo Level với phân trang
    public Page<ToeicSpeaking> getByLevelWithPagination(com.fit.speakingservice.constant.Level level, Pageable pageable) {
        return toeicSpeakingRepository.findByQuestionLevel(level, pageable);
    }

    // Phương thức lọc TOEIC speaking theo Level và QuestionType với phân trang
    public Page<ToeicSpeaking> getByLevelAndTypeWithPagination(com.fit.speakingservice.constant.Level level, QuestionType questionType, Pageable pageable) {
        return toeicSpeakingRepository.findByQuestionLevelAndQuestionType(level, questionType, pageable);
    }

    // Phương thức chấm điểm phần thi nói của thí sinh gọi sang OpenAIService
    public String evaluateSpeaking(Long questionId, MultipartFile audioFile) {
        ToeicSpeaking question = toeicSpeakingRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with ID: " + questionId));

        // Lấy transcript từ AssemblyAI
        String transcript = assemblyAIClient.transcribe(audioFile);
        if (transcript.isEmpty()) {
            throw new RuntimeException("Unable to transcribe audio.");
        }

        System.out.println("=== Transcript === " + transcript);


        // Gửi transcript sang OpenAI để chấm điểm
        String evaluationJson = openAIService.evaluateSpeakingAnswer(
                question.getQuestionType().name(),
                question.getQuestionContent(),
                question.getImageUrl(),
                question.getQuestionLevel().name(),
                transcript
        );

        // Gộp tất cả lại thành JSON hoàn chỉnh
        try {
            JsonNode evaluationNode = objectMapper.readTree(evaluationJson);

            Map<String, Object> questionInfo = new HashMap<>();
            questionInfo.put("id", question.getId());
            questionInfo.put("type", question.getQuestionType() != null ? question.getQuestionType().name() : null);
            questionInfo.put("content", question.getQuestionContent());
            questionInfo.put("image_url", question.getImageUrl());
            questionInfo.put("level", question.getQuestionLevel() != null ? question.getQuestionLevel().name() : null);

            Map<String, Object> transcriptInfo = Map.of("original", transcript);

            Map<String, Object> result = new HashMap<>();
            result.put("question", questionInfo);
            result.put("transcript", transcriptInfo);
            result.put("evaluation", evaluationNode);

            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);

        } catch (Exception e) {
            System.out.println("Failed to merge evaluation result" + e);
            throw new RuntimeException("Failed to build response JSON", e);
        }
    }
}
