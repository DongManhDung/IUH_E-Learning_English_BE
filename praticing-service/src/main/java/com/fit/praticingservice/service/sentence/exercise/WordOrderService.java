package com.fit.praticingservice.service.sentence.exercise;

import com.fit.praticingservice.dto.request.exercise.WordOrderHintRequest;
import com.fit.praticingservice.dto.response.exercise.WordOrderCheckResponse;
import com.fit.praticingservice.dto.response.exercise.WordOrderHintResponse;
import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.repository.SentenceRepository;
import com.fit.praticingservice.service.sentence.SentenceService;
import lombok.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class WordOrderService {
    private final SentenceRepository sentenceRepository;

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_KEY_PREFIX = "wordorder:";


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

            if (detectedTopic.equalsIgnoreCase(userTopic)) {
                matchedSentences.add(s);
            }
        }

        if (matchedSentences.isEmpty()) {
            throw new RuntimeException("Không tìm thấy câu nào cho topic: " + userTopic);
        }

        // Random 1 câu
        Sentence sentence = matchedSentences.get(new Random().nextInt(matchedSentences.size()));

        // Tách từ & shuffle
        String[] words = sentence.getEnglishSentence().split(" ");
        List<String> shuffledWords = new ArrayList<>(Arrays.asList(words));
        Collections.shuffle(shuffledWords);

        // Lưu trạng thái vào Redis
        Map<String, Object> redisData = new HashMap<>();
        redisData.put("shuffledWords", shuffledWords);
        redisData.put("userAnswer", new ArrayList<String>());
        redisTemplate.opsForValue().set(REDIS_KEY_PREFIX + sentence.getId(), redisData);

        // Trả về client
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("SentenceId", sentence.getId());
        result.put("question", "Arrange the words to form a correct sentence:");
        result.put("shuffledWords", shuffledWords);

        return result;
    }

    // Tạo bài tập sắp xếp từ duy nhất theo id
    public Map<String, Object> generateWordOrderExerciseBySentenceId(Long sentenceId) {
        Sentence sentence = sentenceRepository.findById(sentenceId)
                .orElseThrow(() -> new RuntimeException("Sentence not found"));

        // Tách từ & shuffle
        String[] words = sentence.getEnglishSentence().split(" ");
        List<String> shuffledWords = new ArrayList<>(Arrays.asList(words));
        Collections.shuffle(shuffledWords);

        // Lưu trạng thái vào Redis
        Map<String, Object> redisData = new HashMap<>();
        redisData.put("shuffledWords", shuffledWords);
        redisData.put("userAnswer", new ArrayList<String>());
        redisTemplate.opsForValue().set(REDIS_KEY_PREFIX + sentence.getId(), redisData);

        // Trả về client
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


    // Nâng cao
    // Tạo gợi ý sắp xếp từ - có dùng redis cache
    public WordOrderHintResponse getHint(WordOrderHintRequest request) {
        Long sentenceId = request.getSentenceId();
        String redisKey = REDIS_KEY_PREFIX + sentenceId;

        // Lấy trạng thái từ Redis
        Map<String, Object> redisData = (Map<String, Object>) redisTemplate.opsForValue().get(redisKey);
        if (redisData == null) throw new RuntimeException("Exercise state not found. Call getWordOrderExercise first.");

        // Các mảng trạng thái
        List<Map<String, Object>> hintedWords = redisData.containsKey("hintedWords")
                ? (List<Map<String, Object>>) redisData.get("hintedWords")
                : new ArrayList<>();

        List<String> shuffledWords = new ArrayList<>((List<String>) redisData.get("shuffledWords"));
        List<String> userAnswer = new ArrayList<>((List<String>) redisData.get("userAnswer"));

        if (shuffledWords.isEmpty()) throw new RuntimeException("No remaining words to hint");

        // Random chọn từ hint theo index để tránh trùng
        Random random = new Random();
        int idx = random.nextInt(shuffledWords.size());
        String wordToHint = shuffledWords.remove(idx);

        // Lấy câu gốc
        Sentence sentence = sentenceRepository.findById(sentenceId)
                .orElseThrow(() -> new RuntimeException("Sentence not found"));
        String[] correctWords = sentence.getEnglishSentence().split(" ");

        // Tìm tất cả vị trí phù hợp với từ hint và chưa được userAnswer fill
        List<Integer> availablePositions = new ArrayList<>();
        for (int i = 0; i < correctWords.length; i++) {
            if (correctWords[i].equals(wordToHint) &&
                    (userAnswer.size() <= i || userAnswer.get(i).isEmpty())) {
                availablePositions.add(i);
            }
        }

        if (availablePositions.isEmpty()) {
            throw new RuntimeException("No available position for hint word");
        }

        // Chọn ngẫu nhiên 1 vị trí trống
        int position = availablePositions.get(random.nextInt(availablePositions.size()));

        // padding userAnswer
        while (userAnswer.size() <= position) {
            userAnswer.add("");
        }
        userAnswer.set(position, wordToHint);

        Map<String, Object> newHint = new HashMap<>();
        newHint.put("word", wordToHint);
        newHint.put("position", position);
        hintedWords.add(newHint);

        // Update trạng thái Redis
        Map<String, Object> newRedisData = new HashMap<>();
        newRedisData.put("hintedWords", hintedWords);
        newRedisData.put("shuffledWords", shuffledWords);
        newRedisData.put("userAnswer", userAnswer);
        redisTemplate.opsForValue().set(redisKey, newRedisData);

        WordOrderHintResponse response = new WordOrderHintResponse();
        response.setHintedWords(hintedWords);
        response.setRemainingShuffledWords(shuffledWords);
        response.setUserAnswer(userAnswer);

        return response;
    }

    // Reset gợi ý sắp xếp từ - giải phóng redis
    public void resetHint(Long sentenceId) {
        String redisKey = REDIS_KEY_PREFIX + sentenceId;
        Sentence sentence = sentenceRepository.findById(sentenceId)
                .orElseThrow(() -> new RuntimeException("Sentence not found"));

        // Khởi tạo shuffledWords mới từ câu gốc
        String[] words = sentence.getEnglishSentence().split(" ");
        List<String> shuffledWords = new ArrayList<>(Arrays.asList(words));
        Collections.shuffle(shuffledWords);

        // Reset toàn bộ trạng thái
        Map<String, Object> redisData = new HashMap<>();
        redisData.put("shuffledWords", shuffledWords);
        redisData.put("userAnswer", new ArrayList<String>());
        redisData.put("hintedWords", new ArrayList<Map<String,Object>>());

        redisTemplate.opsForValue().set(redisKey, redisData);
    }
}
