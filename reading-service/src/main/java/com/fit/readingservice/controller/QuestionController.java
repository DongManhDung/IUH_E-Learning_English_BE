package com.fit.readingservice.controller;

import com.fit.readingservice.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reading_service/api/question")
@RequiredArgsConstructor
public class QuestionController {
    private final ItemService itemService;

    // Gợi ý các từ vựng quan trọng theo questionId
    @GetMapping("/important-words-by-questionId")
    public ResponseEntity<List<String>> getImportantWords(@RequestParam("questionId") Long questionId) {
        List<String> words = itemService.getImportantWordsForQuestion(questionId);
        return ResponseEntity.ok(words);
    }
}
