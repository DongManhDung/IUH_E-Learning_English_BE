package com.fit.speakingservice.service;

import com.fit.speakingservice.constant.QuestionType;
import com.fit.speakingservice.entity.ToeicSpeaking;
import com.fit.speakingservice.repository.ToeicSpeakingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class ToeicSpeakingService {
    private final ToeicSpeakingRepository toeicSpeakingRepository;
    private final OpenAIService openAIService;

    // Tạo các phương thức CRUD cơ bản
    public List<ToeicSpeaking> getAll() {
        return toeicSpeakingRepository.findAll();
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

    // Phương thức chấm điểm phần thi nói của thí sinh gọi sang OpenAIService
    public String evaluateSpeaking(Long questionId, MultipartFile audioFile) {
        ToeicSpeaking question = toeicSpeakingRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found with ID: " + questionId));

        // Gửi file lên OpenAI để lấy transcript
        String transcript = openAIService.transcribeAudio(audioFile);
        if (transcript.isEmpty()) {
            throw new RuntimeException("Unable to transcribe audio.");
        }

        // Gửi sang OpenAI chấm điểm
        return openAIService.evaluateSpeakingAnswer(
                question.getQuestionType().name(),
                question.getQuestionContent(),
                question.getImageUrl(),
                question.getQuestionLevel().name(),
                transcript
        );
    }
}
