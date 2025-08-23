package com.fit.praticingservice.service.sentence.exercise;

import com.fit.praticingservice.dto.response.exercise.WordOrderCheckResponse;
import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.repository.SentenceRepository;
import com.fit.praticingservice.service.sentence.SentenceService;
import lombok.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class WordOrderService {
    private final SentenceRepository sentenceRepository;


    // Sử dụng lại topicKeywords từ SentenceService
    private static final Map<String, List<String>> topicKeywords = SentenceService.topicKeywords;

    // Tạo bài tập sắp xếp từ (Word Order) dựa trên topic người dùng chọn
    public Map<String, Object> generateWordOrderExercise(String userTopic) {
        List<Sentence> sentences = sentenceRepository.findAll();
        List<Sentence> matchedSentences = new ArrayList<>();

        // Detect topic cho từng câu
        for (Sentence s : sentences) {
            String text = (s.getEnglishSentence() + " " + s.getVietnameseTranslation()).toLowerCase();
            String detectedTopic = "General";

            for (Map.Entry<String, List<String>> entry : topicKeywords.entrySet()) {
                for (String keyword : entry.getValue()) {
                    if (text.contains(keyword.toLowerCase())) {
                        detectedTopic = entry.getKey();
                        break;
                    }
                }
                if (!detectedTopic.equals("General")) break;
            }

            // Nếu topic match user chọn → thêm vào danh sách
            if (detectedTopic.equalsIgnoreCase(userTopic)) {
                matchedSentences.add(s);
            }
        }

        if (matchedSentences.isEmpty()) {
            throw new RuntimeException("Không tìm thấy câu nào cho topic: " + userTopic);
        }

        Sentence sentence = matchedSentences.get(new Random().nextInt(matchedSentences.size()));

        // Tách từ & shuffle
        String[] words = sentence.getEnglishSentence().split(" ");
        List<String> shuffledWords = new ArrayList<>(Arrays.asList(words));
        Collections.shuffle(shuffledWords);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("SentenceId", sentence.getId());
        result.put("question", "Arrange the words to form a correct sentence:");
        result.put("shuffledWords", shuffledWords);

        return result;
    }

    // Check đáp án sắp xếp từ
    public WordOrderCheckResponse checkWordOrderAnswer(Long sentenceId, List<String> userWords) {
        Sentence sentence = sentenceRepository.findById(sentenceId)
                .orElseThrow(() -> new RuntimeException("Sentence not found"));

        // Ghép từ người dùng thành câu
        StringJoiner userAnswerStr = new StringJoiner(" ");
        for (String w : userWords) {
            userAnswerStr.add(w);
        }

        String correctAnswer = sentence.getEnglishSentence().trim();
        boolean isCorrect = correctAnswer.equalsIgnoreCase(userAnswerStr.toString().trim());

        // Mảng từ câu gốc
        List<String> correctWords = Arrays.asList(correctAnswer.split(" "));

        WordOrderCheckResponse response = new WordOrderCheckResponse();
        response.setResult(isCorrect);
        response.setUserAnswer(userWords);
        response.setCorrectWords(correctWords);
        response.setVietnameseTranslation(sentence.getVietnameseTranslation());

        if (isCorrect) {
            response.setQuestion(correctAnswer);
        } else {
            response.setCorrectAnswer(correctAnswer);
        }

        return response;
    }

}
