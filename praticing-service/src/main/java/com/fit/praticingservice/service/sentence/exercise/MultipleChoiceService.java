package com.fit.praticingservice.service.sentence.exercise;

import com.fit.praticingservice.dto.MultipleChoiceDTO;
import com.fit.praticingservice.dto.response.exercise.MultipleChoiceResponse;
import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.repository.SentenceRepository;
import com.fit.praticingservice.service.sentence.SentenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class MultipleChoiceService {
    private final SentenceRepository sentenceRepository;

    // Tạo danh sách câu hỏi trắc nghiệm ngẫu nhiên
    public MultipleChoiceDTO generateRandomMCQ() {
        List<Sentence> allSentences = sentenceRepository.findAll();
        if (allSentences.isEmpty()) return null;

        Collections.shuffle(allSentences);
        Sentence correctSentence = allSentences.get(0);

        Set<String> optionsSet = new HashSet<>();
        // Tạo boolean để biết chia case random: true => EN->VI, false => VI->EN
        boolean enToVi = Math.random() < 0.5;
        if (enToVi) {
            // Question English, option Vietnamese
            optionsSet.add(correctSentence.getVietnameseTranslation());
            int j = 1;
            while (optionsSet.size() < 4 && j < allSentences.size()) {
                optionsSet.add(allSentences.get(j).getVietnameseTranslation());
                j++;
            }
            // Đảo trộn các options
            List<String> options = new ArrayList<>(optionsSet);
            Collections.shuffle(options);

            return new MultipleChoiceDTO(
                    correctSentence.getEnglishSentence(),
                    options
            );

        } else {
            // Question Vietnamese, option English
            optionsSet.add(correctSentence.getEnglishSentence());
            int j = 1;
            while (optionsSet.size() < 4 && j < allSentences.size()) {
                optionsSet.add(allSentences.get(j).getEnglishSentence());
                j++;
            }
            // Đảo trộn các options
            List<String> options = new ArrayList<>(optionsSet);
            Collections.shuffle(options);
            return new MultipleChoiceDTO(
                    correctSentence.getVietnameseTranslation(),
                    options
            );
        }
    }

    // Phương thức tạo câu hỏi trắc nghiệm ngẫu nhiên duy nhất theo id
    public MultipleChoiceDTO generateMCQBySentenceId(Long sentenceId) {
        Optional<Sentence> optionalSentence = sentenceRepository.findById(sentenceId);
        if (optionalSentence.isEmpty()) return null;

        Sentence correctSentence = optionalSentence.get();
        List<Sentence> allSentences = sentenceRepository.findAll();
        Collections.shuffle(allSentences);

        Set<String> optionsSet = new HashSet<>();
        // Tạo boolean để biết chia case random: true => EN->VI, false => VI->EN
        boolean enToVi = Math.random() < 0.5;
        if (enToVi) {
            // Question English, option Vietnamese
            optionsSet.add(correctSentence.getVietnameseTranslation());
            int j = 0;
            while (optionsSet.size() < 4 && j < allSentences.size()) {
                if (!allSentences.get(j).getId().equals(sentenceId)) {
                    optionsSet.add(allSentences.get(j).getVietnameseTranslation());
                }
                j++;
            }
            // Đảo trộn các options
            List<String> options = new ArrayList<>(optionsSet);
            Collections.shuffle(options);

            return new MultipleChoiceDTO(
                    correctSentence.getEnglishSentence(),
                    options
            );

        } else {
            // Question Vietnamese, option English
            optionsSet.add(correctSentence.getEnglishSentence());
            int j = 0;
            while (optionsSet.size() < 4 && j < allSentences.size()) {
                if (!allSentences.get(j).getId().equals(sentenceId)) {
                    optionsSet.add(allSentences.get(j).getEnglishSentence());
                }
                j++;
            }
            // Đảo trộn các options
            List<String> options = new ArrayList<>(optionsSet);
            Collections.shuffle(options);
            return new MultipleChoiceDTO(
                    correctSentence.getVietnameseTranslation(),
                    options
            );
        }
    }

    // Check đáp án trắc nghiệm
    public MultipleChoiceResponse checkAnswer(MultipleChoiceDTO questionDTO, String selectedAnswer) {
        List<Sentence> sentences = sentenceRepository.findAll();

        // Tìm câu gốc trong DB
        for (Sentence s : sentences) {
            if (s.getEnglishSentence().equalsIgnoreCase(questionDTO.getQuestionText())) {
                // EN->VI
                boolean correct = s.getVietnameseTranslation().equalsIgnoreCase(selectedAnswer);
                return new MultipleChoiceResponse(questionDTO.getQuestionText(), selectedAnswer, correct, s.getVietnameseTranslation());
            }
            if (s.getVietnameseTranslation().equalsIgnoreCase(questionDTO.getQuestionText())) {
                // VI->EN
                boolean correct = s.getEnglishSentence().equalsIgnoreCase(selectedAnswer);
                return new MultipleChoiceResponse(questionDTO.getQuestionText(), selectedAnswer, correct, s.getEnglishSentence());
            }
        }
        return new MultipleChoiceResponse(questionDTO.getQuestionText(), selectedAnswer, false, "Not found");
    }
}
