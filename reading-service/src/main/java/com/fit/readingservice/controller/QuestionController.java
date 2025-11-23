package com.fit.readingservice.controller;

import com.fit.readingservice.constant.QuestionLevel;
import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.entity.Question;
import com.fit.readingservice.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reading-service/api/question")
@RequiredArgsConstructor
public class QuestionController {
    private final QuestionService questionService;

    // Gợi ý các từ vựng quan trọng theo questionId
    @GetMapping("/important-words-by-questionId")
    public ResponseEntity<List<String>> getImportantWords(@RequestParam("questionId") Long questionId) {
        List<String> words = questionService.getImportantWordsForQuestion(questionId);
        return ResponseEntity.ok(words);
    }

    // Xem gợi ý đáp án
    @GetMapping("/hint/{id}")
    public ResponseEntity<String> getHintForQuestion(@PathVariable Long id) {
        String hint = questionService.generateHint(id);
        return ResponseEntity.ok(hint);
    }

    // Lấy các câu hỏi
    @GetMapping("/all")
    public List<Question> getAllQuestions() {
        return questionService.getAllQuestions();
    }

    // Lấy câu hỏi theo ID
    @GetMapping("/{id}")
    public ResponseEntity<Question> getQuestionById(@PathVariable Long id) {
        Question question = questionService.getQuestionById(id);
        if (question != null) {
            return ResponseEntity.ok(question);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/by-section")
    public Object getQuestionsBySection(
            @RequestParam SectionTitle sectionTitle,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return questionService.getBySectionSmart(sectionTitle, page, size);
    }

    @GetMapping("/by-section-and-level")
    public Object getQuestionsBySection(
            @RequestParam SectionTitle sectionTitle,
            @RequestParam(required = false) QuestionLevel level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return questionService.getBySectionAndLevel(sectionTitle, level, page, size);
    }

    @GetMapping("/search")
    public Object searchQuestions(
            @RequestParam SectionTitle sectionTitle,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return questionService.searchQuestionsSmart(sectionTitle, keyword, page, size);
    }

    // Update question by id
    @PutMapping("/{id}")
    public ResponseEntity<Question> updateQuestion(
            @PathVariable Long id,
            @RequestBody Question updatedQuestion
    ) {
        Question question = questionService.updateQuestion(id, updatedQuestion);
        return ResponseEntity.ok(question);
    }
}
