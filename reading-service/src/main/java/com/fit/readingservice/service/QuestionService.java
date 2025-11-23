package com.fit.readingservice.service;

import com.fit.readingservice.constant.QuestionLevel;
import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.entity.Item;
import com.fit.readingservice.entity.Question;
import com.fit.readingservice.repository.ItemRepository;
import com.fit.readingservice.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final ItemRepository itemRepository;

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

    // Lấy Page theo sectionTitle nhưng áp dụng logic phân loại
    public Object getBySectionSmart(SectionTitle sectionTitle, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        // PART 5 → trả Page<Question>
        if (sectionTitle == SectionTitle.INCOMPLETE_SENTENCES) {
            return questionRepository.findBySectionTitle(sectionTitle.getValue(), pageable);
        }

        // PART 6 + PART 7 → trả Page<Item>
        return itemRepository.findBySection_SectionTitle(sectionTitle, pageable);
    }

    // Lọc question theo sectionTitle và level với phân trang
    public Object getBySectionAndLevel(
            SectionTitle sectionTitle,
            QuestionLevel level,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        // ---- CASE 1: PART 5 → phân trang theo Question ----
        if (sectionTitle == SectionTitle.INCOMPLETE_SENTENCES) {

            if (level == null) {
                return questionRepository.findBySectionTitle(
                        sectionTitle.getValue(),
                        pageable
                );
            }

            return questionRepository.findBySectionTitleAndLevel(
                    sectionTitle.getValue(),
                    level,
                    pageable
            );
        }

        // ---- CASE 2: PART 6 & 7 → phân trang theo Item ----
        Page<Item> itemPage =
                itemRepository.findBySection_SectionTitle(sectionTitle, pageable);

        // Lọc câu hỏi bên trong dựa theo level
        if (level != null) {
            itemPage.forEach(item -> {
                List<Question> filtered = item.getQuestions()
                        .stream()
                        .filter(q -> q.getLevel() == level)
                        .toList();
                item.setQuestions(filtered);
            });
        }

        return itemPage;
    }

    // Tìm kiếm thông minh
    public Object searchQuestionsSmart(
            SectionTitle sectionTitle,
            String keyword,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        // Part 5 → tìm trực tiếp trong Question
        if (sectionTitle == SectionTitle.INCOMPLETE_SENTENCES) {

            if (keyword == null || keyword.isEmpty()) {
                return questionRepository.findBySectionTitle(
                        sectionTitle.getValue(),
                        pageable
                );
            }

            return questionRepository.findBySectionTitleAndQuestionTextContainingIgnoreCase(
                    sectionTitle.getValue(),
                    keyword,
                    pageable
            );
        }

        // Part 6 & 7 → tìm trong Item rồi lọc question bên trong
        Page<Item> itemPage =
                itemRepository.findBySection_SectionTitle(sectionTitle, pageable);

        if (keyword == null || keyword.isEmpty()) {
            return itemPage;
        }

        // Lọc question theo keyword
        List<Item> filteredItems = itemPage.getContent()
                .stream()
                .map(item -> {
                    List<Question> matched = item.getQuestions()
                            .stream()
                            .filter(q ->
                                    q.getQuestionText() != null &&
                                            q.getQuestionText().toLowerCase().contains(keyword.toLowerCase())
                            )
                            .toList();

                    if (matched.isEmpty()) return null;

                    item.setQuestions(matched);
                    return item;
                })
                .filter(Objects::nonNull)
                .toList();

        // Tạo Page mới sau khi lọc
        return new PageImpl<>(filteredItems, pageable, filteredItems.size());
    }

    // Update question theo ID
    public Question updateQuestion(Long id, Question updatedQuestion) {
        Question existingQuestion = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + id));

        existingQuestion.setQuestionText(updatedQuestion.getQuestionText());
        existingQuestion.setOptions(updatedQuestion.getOptions());
        existingQuestion.setCorrectAnswer(updatedQuestion.getCorrectAnswer());
        existingQuestion.setLevel(updatedQuestion.getLevel());

        return questionRepository.save(existingQuestion);
    }
}
