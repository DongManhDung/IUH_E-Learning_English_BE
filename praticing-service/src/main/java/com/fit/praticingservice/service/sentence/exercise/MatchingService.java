package com.fit.praticingservice.service.sentence.exercise;

import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.repository.SentenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class MatchingService {
    private final SentenceRepository sentenceRepository;

    // Hàm tạo bài tập ghép đôi với n câu
    public Map<String, List<String>> generateMatchingExercise(int numSentences) {
        List<Sentence> allSentences = sentenceRepository.findAll();

        if (numSentences > allSentences.size()) {
            numSentences = allSentences.size();
        }

        Collections.shuffle(allSentences);
        List<Sentence> selectedSentences = allSentences.subList(0, numSentences);

        List<String> englishList = new ArrayList<>();
        List<String> vietnameseList = new ArrayList<>();
        for (Sentence s : selectedSentences) {
            englishList.add(s.getEnglishSentence());
            vietnameseList.add(s.getVietnameseTranslation());
        }

        Collections.shuffle(vietnameseList);

        Map<String, List<String>> result = new LinkedHashMap<>();
        result.put("englishSentences", englishList);
        result.put("vietnameseSentences", vietnameseList);

        return result;
    }

    // Kiểm tra kết quả ghép đôi
    public Map<String, Object> checkMatchingResult(List<Map<String, String>> userPairs) {
        Map<String, Object> result = new HashMap<>();
        int correctCount = 0;
        List<Boolean> correctness = new ArrayList<>();

        List<Sentence> allSentences = sentenceRepository.findAll();
        Map<String, String> answerMap = new HashMap<>();
        for (Sentence s : allSentences) {
            answerMap.put(s.getEnglishSentence(), s.getVietnameseTranslation());
        }

        List<Map<String, String>> correctPairs = new ArrayList<>();

        for (Map<String, String> pair : userPairs) {
            String viet = pair.get("vietnamese");
            String eng = pair.get("english");

            boolean isCorrect = answerMap.containsKey(eng) && answerMap.get(eng).equals(viet);
            correctness.add(isCorrect);

            if (isCorrect) {
                // Câu đúng
                correctCount++;
            } else {
                // Câu sai → Trả về cặp đúng từ DB cho người dùng xem
                String correctViet = answerMap.getOrDefault(eng, "(Không tìm thấy)");
                correctPairs.add(Map.of(
                        "english", eng,
                        "correctVietnamese", correctViet
                ));
            }
        }

        result.put("correctCount", correctCount);
        result.put("total", userPairs.size());
        result.put("correctness", correctness);
        result.put("correctPairs", correctPairs);

        return result;
    }
}
