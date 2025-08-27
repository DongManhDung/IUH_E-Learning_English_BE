package com.fit.praticingservice.controller;

import com.fit.praticingservice.constant.PartOfSpeech;
import com.fit.praticingservice.dto.FlashcardDTO;
import com.fit.praticingservice.dto.request.WordRequest;
import com.fit.praticingservice.entity.Word;
import com.fit.praticingservice.service.word.WordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/praticing-service/api/word")
@RequiredArgsConstructor
public class WordController {
    private final WordService wordService;

    // Hiển thị tất cả các từ
    @GetMapping("/all")
    public List<Word> getAllWords() {
        return wordService.getAllWords();
    }

    // Lấy từ theo ID
    @GetMapping("/{id}")
    public Word getWordById(@PathVariable("id") Long id) {
        return wordService.getWordById(id);
    }

    // Thêm từ mới
    @PostMapping("/add")
    public Word addNewWord(@RequestBody WordRequest wordRequest) {
        return wordService.addNewWord(wordRequest);
    }

    // Cập nhật từ
    @PutMapping("/update/{id}")
    public Word updateWord(@PathVariable("id") Long id, @RequestBody WordRequest wordRequest) {
        return wordService.updateWord(id, wordRequest);
    }

    // Xoá từ
    @DeleteMapping("/delete/{id}")
    public void deleteWord(@PathVariable("id") Long id) {
        wordService.deleteWord(id);
    }

    // Tìm kiếm từ theo keyword
    @GetMapping("/get-words-by-keyword")
    public List<Word> searchWords(@RequestParam("keyword") String keyword) {
        return wordService.searchWords(keyword);
    }

    // Lọc từ theo từ loại bao gồm cả tiếng Anh và tiếng Việt
    @GetMapping("/get-words-by-part-of-speech-or-vn")
    public List<Word> filterByPartOfSpeech(@RequestParam("keyword") String keyword) {
        return wordService.getWordsByPartOfSpeech(keyword);
    }

    // Tìm kiếm từ đúng 100%
    @GetMapping("/get-word-by-name")
    public ResponseEntity<?> searchWord(@RequestParam String name) {
        return wordService.findExactWord(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Lấy ngẫu nhiên 1 từ làm flashcard
    @GetMapping("/exercise/flashcard/random" )
    public List<FlashcardDTO> getRandomFlashcard() {
        return wordService.getRandomFlashcard();
    }
}
