package com.fit.praticingservice.service.word.exercise;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.dto.word.exercise.scrambleWord.ScrambleWordAnswer;
import com.fit.praticingservice.dto.word.exercise.scrambleWord.ScrambleWordQuestion;
import com.fit.praticingservice.dto.word.exercise.scrambleWord.ScrambleWordResult;
import com.fit.praticingservice.entity.Word;
import com.fit.praticingservice.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class WordScrambleService {
    private final WordRepository wordRepository;

    // Bảng chữ cái để tạo các lựa chọn sai
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz";

    // Tạo câu hỏi Scramble, có dựa vào level để lấy từ phù hợp
    public ScrambleWordQuestion generateScrambleQuestion() {
        List<Word> allWords = wordRepository.findAll();
        Collections.shuffle(allWords);
        Word word = allWords.get(0);

        String original = word.getName();

        // Tách từ gốc thành ký tự
        List<String> letters = new ArrayList<>();
        for (char c : original.toCharArray()) {
            letters.add(String.valueOf(c));
        }

        // Xác định số lượng ký tự rác dựa vào độ dài từ
        int extraLetters = getExtraLettersCount(original.length());

        Random random = new Random();
        for (int i = 0; i < extraLetters; i++) {
            char randomChar = ALPHABET.charAt(random.nextInt(ALPHABET.length()));
            letters.add(String.valueOf(randomChar));
        }

        Collections.shuffle(letters);

        ScrambleWordQuestion question = new ScrambleWordQuestion();
        question.setWordId(word.getId());
        question.setName(word.getName());
        question.setMeaning(word.getMeaning());
        question.setScrambledLetters(letters);
        return question;
    }
    private int getExtraLettersCount(int wordLength) {
        if (wordLength <= 3) return 2;
        if (wordLength <= 5) return 3 + new Random().nextInt(2);
        if (wordLength <= 7) return 4 + new Random().nextInt(3);
        return 5 + new Random().nextInt(3);
    }

    // Kiểm tra câu trả lời
    public ScrambleWordResult checkAnswer(ScrambleWordAnswer answer) {
        Optional<Word> opt = wordRepository.findById(answer.getWordId());
        if (opt.isEmpty()) return null;

        Word word = opt.get();
        boolean correct = word.getName().equalsIgnoreCase(answer.getAnswer());

        ScrambleWordResult result = new ScrambleWordResult();
        result.setCorrect(correct);
        result.setCorrectAnswer(word.getName());
        result.setMeaning(word.getMeaning());
        return result;
    }
}