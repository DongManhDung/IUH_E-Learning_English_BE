package com.fit.praticingservice.service.word.exercise;

import com.fit.praticingservice.dto.word.exercise.multipleChoice.WordMCQResult;
import com.fit.praticingservice.dto.word.exercise.multipleChoice.WordMCQQuestion;
import com.fit.praticingservice.entity.Word;
import com.fit.praticingservice.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WordMultipleChoiceService {
    private final WordRepository wordRepository;

    // Tạo câu hỏi multiple choice
    public WordMCQQuestion getRandomMCQQuestion(boolean engToVie) {
        List<Word> allWords = wordRepository.findAll();
        Collections.shuffle(allWords);
        Word word = allWords.get(0);

        List<String> options = new ArrayList<>();
        if (engToVie) {
            options.add(word.getMeaning());
            Collections.shuffle(allWords);
            for (Word w : allWords) {
                if (!w.getId().equals(word.getId()) && options.size() < 4) {
                    options.add(w.getMeaning());
                }
            }
            Collections.shuffle(options);
            WordMCQQuestion question = new WordMCQQuestion();
            question.setWordId(word.getId());
            question.setQuestionText("What is the meaning of '" + word.getName() + "'?");
            question.setOptions(options);
            question.setEngToVie(true);
            return question;
        } else {
            options.add(word.getName());
            Collections.shuffle(allWords);
            for (Word w : allWords) {
                if (!w.getId().equals(word.getId()) && options.size() < 4) {
                    options.add(w.getName());
                }
            }
            Collections.shuffle(options);
            WordMCQQuestion question = new WordMCQQuestion();
            question.setWordId(word.getId());
            question.setQuestionText("Which English word matches '" + word.getMeaning() + "'?");
            question.setOptions(options);
            question.setEngToVie(false);
            return question;
        }
    }

    // Trả lời câu hỏi multiple choice - chỉ trả về đáp án đúng
    public WordMCQResult checkAnswer(Long wordId, String selectedAnswer, boolean engToVie) {
        Word word = wordRepository.findById(wordId)
                .orElseThrow(() -> new RuntimeException("Word not found"));

        boolean isCorrect;
        String correctAnswer;

        if (engToVie) {
            correctAnswer = word.getMeaning();
        } else {
            correctAnswer = word.getName();
        }

        isCorrect = correctAnswer.equals(selectedAnswer);

        WordMCQResult result = new WordMCQResult();
        result.setWordId(wordId);
        result.setCorrect(isCorrect);
        result.setCorrectAnswer(correctAnswer);
        return result;
    }
}
