package com.fit.praticingservice.service.sentence.exercise;

import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.repository.SentenceRepository;
import com.fit.praticingservice.service.sentence.SentenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TranslationService {
    private final SentenceRepository sentenceRepository;
    private final Random random = new Random();

    // Lấy 20 từ khóa theo chủ đề từ SentenceService
    private static final Map<String, List<String>> topicKeywords = SentenceService.topicKeywords;

    // Tạo bài tập dịch câu từ topic đã chọn, từ tiếng Anh sang tiếng Việt hoặc ngược lại
    public Map<String, Object> generateTranslationExercise(String topic) {
        if (!topicKeywords.containsKey(topic)) {
            throw new IllegalArgumentException("Topic not found: " + topic);
        }

        List<String> keywords = topicKeywords.get(topic);

        // Tìm câu có chứa ít nhất 1 keyword
        List<Sentence> matchedSentences = sentenceRepository.findAll().stream()
                .filter(s -> keywords.stream().anyMatch(k ->
                        s.getEnglishSentence().toLowerCase().contains(k.toLowerCase())
                                || s.getVietnameseTranslation().toLowerCase().contains(k.toLowerCase())))
                .collect(Collectors.toList());

        if (matchedSentences.isEmpty()) {
            throw new RuntimeException("No sentences found for topic: " + topic);
        }

        Random random = new Random();
        Sentence selected = matchedSentences.get(random.nextInt(matchedSentences.size()));

        Map<String, Object> exercise = new LinkedHashMap<>();
        exercise.put("sentence_id", selected.getId());

        // Random chọn hướng dịch
        boolean engToVie = random.nextBoolean();

        if (engToVie) {
            exercise.put("question", "Translate this sentence into Vietnamese:");
            exercise.put("english_sentence", selected.getEnglishSentence());
            exercise.put("direction", "eng_to_vie");
        } else {
            exercise.put("question", "Translate this sentence into English:");
            exercise.put("vietnamese_sentence", selected.getVietnameseTranslation());
            exercise.put("direction", "vie_to_eng");
        }

        return exercise;
    }

    // Tạo bài tập dịch câu từ topic theo id và direction
    public Map<String, Object> generateTranslationExerciseById(Long sentenceId, String direction) {
        Sentence sentence = sentenceRepository.findById(sentenceId)
                .orElseThrow(() -> new RuntimeException("Sentence not found"));

        Map<String, Object> exercise = new LinkedHashMap<>();
        exercise.put("sentence_id", sentence.getId());

        if ("eng_to_vie".equalsIgnoreCase(direction)) {
            exercise.put("question", "Translate this sentence into Vietnamese:");
            exercise.put("english_sentence", sentence.getEnglishSentence());
            exercise.put("direction", "eng_to_vie");
        } else if ("vie_to_eng".equalsIgnoreCase(direction)) {
            exercise.put("question", "Translate this sentence into English:");
            exercise.put("vietnamese_sentence", sentence.getVietnameseTranslation());
            exercise.put("direction", "vie_to_eng");
        } else {
            throw new IllegalArgumentException("Invalid direction: " + direction);
        }

        return exercise;
    }

    // Kiểm tra đáp án dịch câu
    /* Vì bài dịch này khó nên quy ước độ chính xác rằng:
    * accuracy >= 90% -> Correct
    * 60% <= accuracy < 90% → "Almost correct"
    * và < 60% → "Incorrect" */
    // Có màu sắc theo kết quả sau khi làm bài đẩy lên FE (đỏ, vàng cam, xanh lá)
    public Map<String, Object> checkTranslationAnswer(Long sentenceId, String userAnswer, String direction) {
        Sentence sentence = sentenceRepository.findById(sentenceId)
                .orElseThrow(() -> new RuntimeException("Sentence not found"));

        String correctAnswer;
        if ("eng_to_vie".equalsIgnoreCase(direction)) {
            correctAnswer = sentence.getVietnameseTranslation();
        } else if ("vie_to_eng".equalsIgnoreCase(direction)) {
            correctAnswer = sentence.getEnglishSentence();
        } else {
            throw new IllegalArgumentException("Invalid direction: " + direction);
        }

        // Chuẩn hóa text
        String normalizedCorrect = correctAnswer.toLowerCase()
                .replaceAll("[^a-zA-Z0-9áàảãạăắằẳẵặâấầẩẫậéèẻẽẹêếềểễệíìỉĩịóòỏõọôốồổỗộơớờởỡợúùủũụưứừửữựýỳỷỹỵ ]", "");
        String normalizedUser = userAnswer.toLowerCase()
                .replaceAll("[^a-zA-Z0-9áàảãạăắằẳẵặâấầẩẫậéèẻẽẹêếềểễệíìỉĩịóòỏõọôốồổỗộơớờởỡợúùủũụưứừửữựýỳỷỹỵ ]", "");

        List<String> correctWords = Arrays.asList(normalizedCorrect.split("\\s+"));
        List<String> userWords = Arrays.asList(normalizedUser.split("\\s+"));

        long matched = userWords.stream().filter(correctWords::contains).count();
        double accuracy = (double) matched / correctWords.size() * 100;

        // Làm tròn 2 chữ số thập phân
        accuracy = Math.round(accuracy * 100.0) / 100.0;

        String result;
        if (accuracy >= 90.0) {
            result = "Correct";
        } else if (accuracy >= 60.0) {
            result = "Almost correct";
        } else {
            result = "Incorrect";
        }

        // Màu sắc theo kết quả
        String color;
        if (accuracy >= 90.0) {
            result = "Correct";
            // xanh lá
            color = "#4CAF50";
        } else if (accuracy >= 60.0) {
            result = "Almost correct";
            // vàng cam
            color = "#FFC107";
        } else {
            result = "Incorrect";
            // đỏ chét
            color = "#F44336";
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("direction", direction);
        response.put("user_answer", userAnswer);
        response.put("correct_answer", correctAnswer);
        response.put("accuracy", accuracy + "%");
        response.put("result", result);
        response.put("color", color);

        return response;
    }

}
