package com.fit.readingservice.service;

import com.fit.readingservice.entity.Item;
import com.fit.readingservice.entity.Question;
import com.fit.readingservice.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final QuestionRepository questionRepository;

    // Gợi ý các từ vựng quan trọng theo questionId
    public List<String> getImportantWordsForQuestion(Long questionId) {
        Set<String> STOP_WORDS = Set.of(
                "the", "is", "in", "and", "a", "an", "of", "to", "for", "with", "on", "at", "by", "from"
        );

        Optional<Question> optionalQuestion = questionRepository.findById(questionId);
        if(optionalQuestion.isEmpty()){
            throw new RuntimeException("Question not found with id: " + questionId);
        }

        Question question = optionalQuestion.get();
        Item item = question.getItem();

        //Nối toàn bộ nội dung liên quan
        String passageText = item.getPassageText() != null ? item.getPassageText() : "";
        String questionText = question.getQuestionText() != null ? question.getQuestionText() : "";
        String optionsText = question.getOptions() != null ? String.join(" ", question.getOptions()) : "";

        String fullText = passageText + " " + questionText + " " + optionsText;

        //Tiền xử lý text
        String cleanedText = fullText.toLowerCase().replaceAll("[^a-zA-Z0-9 ]", " ");
        String[] tokens = cleanedText.split("\\s+");

        //Tính tần suất từ, loại bỏ stopwords
        Map<String, Integer> freqMap = new HashMap<>();
        for(String token : tokens){
            if(!STOP_WORDS.contains(token) && token.length() > 1){
                freqMap.put(token, freqMap.getOrDefault(token, 0) + 1);
            }
        }

        //Lấy top 3 từ quan trọng
        return freqMap.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    // Xem gợi ý đáp án
    public String generateHint(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        StringBuilder hint = new StringBuilder("Gợi ý: ");

        hint.append("Câu hỏi liên quan đến: '")
                .append(question.getQuestionText())
                .append("'. ");

        if (question.getOptions() != null && !question.getOptions().isEmpty()) {
            hint.append("Trong các đáp án: ");

            int maxHint = Math.min(2, question.getOptions().size());
            for (int i = 0; i < maxHint; i++) {
                hint.append("'").append(question.getOptions().get(i)).append("'");
                if (i < maxHint - 1) hint.append(", ");
            }
            hint.append(" có thể gần nghĩa với đáp án đúng.");
        }

        return hint.toString();
    }

    // Lấy tất cả các câu hỏi
    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    // Lấy câu hỏi theo ID
    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + id));
    }
}
