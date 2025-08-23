package com.fit.praticingservice.service.sentence;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.dto.request.SentenceRequest;
import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.repository.SentenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SentenceService {
    private final SentenceRepository sentenceRepository;

    // Lấy tất cả các câu
    public List<Sentence> getAllSentences() {
        return sentenceRepository.findAll();
    }

    // Lấy câu theo ID
    public Sentence getSentenceById(Long id) {
        return sentenceRepository.findById(id).orElseThrow(() -> new RuntimeException("Sentence not found"));
    }

    // Update câu
    public Sentence updateSentence(Long id, SentenceRequest sentenceRequest) {
        Sentence existingSentence = getSentenceById(id);
        existingSentence.setEnglishSentence(sentenceRequest.getEnglishSentence());
        existingSentence.setVietnameseTranslation(sentenceRequest.getVietnameseTranslation());
        existingSentence.setLevel(sentenceRequest.getLevel());
        return sentenceRepository.save(existingSentence);
    }

    // Xóa câu
    public void deleteSentence(Long id) {
        sentenceRepository.deleteById(id);
    }
    // Lấy các giá trị enum level
    public List<String> getAllLevels() {
        return List.of(Level.BEGINNER.getLevel(), Level.INTERMEDIATE.getLevel(), Level.ADVANCED.getLevel());
    }

    // Thêm câu mới
    public Sentence addSentence(SentenceRequest sentenceRequest) {
        Sentence newSentence = new Sentence();
        newSentence.setEnglishSentence(sentenceRequest.getEnglishSentence());
        newSentence.setVietnameseTranslation(sentenceRequest.getVietnameseTranslation());
        newSentence.setLevel(sentenceRequest.getLevel());
        return sentenceRepository.save(newSentence);
    }

    // Lấy câu ngẫu nhiên theo level
    public List<Sentence> getRandomSentenceByLevel(Level level, int limit) {
        return sentenceRepository.findRandomByLevel(level.name(), limit);
    }

    // Tìm kiếm từ và lọc theo level
    public List<Sentence> searchSentences(Level level, String keyword) {
        return sentenceRepository.searchByLevelAndKeyword(level, keyword);
    }

    // Tạo 20 topic + từ khóa tương ứng
    private static final Map<String, List<String>> topicKeywords = new LinkedHashMap<>();

    static {
        topicKeywords.put("Travel", Arrays.asList("plane", "airport", "hotel", "trip", "ticket", "flight"));
        topicKeywords.put("Business", Arrays.asList("meeting", "office", "report", "money", "contract"));
        topicKeywords.put("Daily life", Arrays.asList("eat", "sleep", "home", "family", "friend"));
        topicKeywords.put("Education", Arrays.asList("school", "student", "teacher", "book", "exam"));
        topicKeywords.put("Health", Arrays.asList("doctor", "hospital", "medicine", "illness", "exercise"));
        topicKeywords.put("Technology", Arrays.asList("computer", "internet", "software", "AI", "phone"));
        topicKeywords.put("Sports", Arrays.asList("football", "basketball", "tennis", "game", "player"));
        topicKeywords.put("Food", Arrays.asList("restaurant", "cook", "meal", "drink", "recipe"));
        topicKeywords.put("Environment", Arrays.asList("pollution", "climate", "nature", "recycle", "earth"));
        topicKeywords.put("Entertainment", Arrays.asList("movie", "music", "game", "show", "actor"));
        topicKeywords.put("Shopping", Arrays.asList("buy", "store", "price", "discount", "clothes"));
        topicKeywords.put("Politics", Arrays.asList("government", "election", "law", "policy", "vote"));
        topicKeywords.put("Science", Arrays.asList("experiment", "research", "physics", "biology", "chemistry"));
        topicKeywords.put("Art", Arrays.asList("painting", "museum", "artist", "design", "sculpture"));
        topicKeywords.put("Finance", Arrays.asList("bank", "investment", "stock", "loan", "budget"));
        topicKeywords.put("History", Arrays.asList("war", "king", "ancient", "empire", "revolution"));
        topicKeywords.put("Transportation", Arrays.asList("car", "train", "bus", "bike", "subway"));
        topicKeywords.put("Weather", Arrays.asList("rain", "sun", "storm", "temperature", "forecast"));
        topicKeywords.put("Relationships", Arrays.asList("friend", "family", "love", "marriage", "relationship"));
        topicKeywords.put("Culture", Arrays.asList("festival", "tradition", "custom", "holiday", "celebration"));
    }

    // Lấy danh sách topic hiện có
    public Set<String> getAllTopics() {
        return topicKeywords.keySet();
    }

    // Lấy câu theo topic người dùng chọn
    public List<Sentence> getSentencesByTopic(String userTopic) {
        List<Sentence> sentences = sentenceRepository.findAll();
        List<Sentence> result = new ArrayList<>();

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
                result.add(s);
            }
        }

        return result;
    }

}
