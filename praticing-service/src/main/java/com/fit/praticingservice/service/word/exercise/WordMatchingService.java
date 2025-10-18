package com.fit.praticingservice.service.word.exercise;

import com.fit.praticingservice.dto.word.exercise.matching.WordMatchingQuiz;
import com.fit.praticingservice.dto.word.exercise.matching.WordMatchingResult;
import com.fit.praticingservice.entity.Word;
import com.fit.praticingservice.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WordMatchingService {
    private final WordRepository wordRepository;

    // Tạo bài tập matching
    public WordMatchingQuiz generateMatchQuiz() {
        List<Word> allWords = wordRepository.findAll();
        Collections.shuffle(allWords);

        // Lấy 5 từ ngẫu nhiên
        List<Word> quizWords = allWords.stream()
                .limit(5)
                .toList();

        // Danh sách từ tiếng Anh
        List<String> englishWords = quizWords.stream()
                .map(Word::getName)
                .toList();

        // Trộn danh sách nghĩa tiếng Việt
        List<String> vietnameseMeanings = quizWords.stream()
                .map(Word::getMeaning)
                .collect(Collectors.toList());
        Collections.shuffle(vietnameseMeanings);

        // Trả về quiz
        return new WordMatchingQuiz(englishWords, vietnameseMeanings);
    }

    // Trả lời bài tập matching
    public WordMatchingResult checkMatchAnswer(Map<String, String> userMatches) {
        Map<String, Boolean> results = new HashMap<>();
        Map<String, String> correctMeanings = new HashMap<>();

        for (Map.Entry<String, String> entry : userMatches.entrySet()) {
            String englishWord = entry.getKey();
            String chosenMeaning = entry.getValue();

            Word correctWord = wordRepository.findByName(englishWord).orElse(null);
            String correctMeaning = (correctWord != null) ? correctWord.getMeaning() : "Không tìm thấy";

            boolean isCorrect = correctWord != null && correctMeaning.equals(chosenMeaning);

            results.put(englishWord, isCorrect);
            correctMeanings.put(englishWord, correctMeaning);
        }

        return new WordMatchingResult(results, correctMeanings);
    }

}
