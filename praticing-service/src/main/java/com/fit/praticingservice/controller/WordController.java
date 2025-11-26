package com.fit.praticingservice.controller;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.dto.word.FlashcardDTO;
import com.fit.praticingservice.dto.request.WordRequest;
import com.fit.praticingservice.dto.word.exercise.matching.WordMatchingQuiz;
import com.fit.praticingservice.dto.word.exercise.matching.WordMatchingResult;
import com.fit.praticingservice.dto.word.exercise.multipleChoice.WordMCQQuestion;
import com.fit.praticingservice.dto.word.exercise.multipleChoice.WordMCQResult;
import com.fit.praticingservice.dto.word.exercise.scrambleWord.ScrambleWordAnswer;
import com.fit.praticingservice.dto.word.exercise.scrambleWord.ScrambleWordQuestion;
import com.fit.praticingservice.dto.word.exercise.scrambleWord.ScrambleWordResult;
import com.fit.praticingservice.entity.Word;
import com.fit.praticingservice.service.sentence.exercise.MatchingService;
import com.fit.praticingservice.service.word.WordService;
import com.fit.praticingservice.service.word.exercise.WordMatchingService;
import com.fit.praticingservice.service.word.exercise.WordMultipleChoiceService;
import com.fit.praticingservice.service.word.exercise.WordScrambleService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/praticing-service/api/word")
@RequiredArgsConstructor
public class WordController {
    private final WordService wordService;

    // Thêm multi-choice service
    private final WordMultipleChoiceService multipleChoiceService;

    // Thêm matching quiz service
    private final WordMatchingService wordMatchingService;

    // Thêm scramble word service
    private final WordScrambleService wordScrambleService;

    // Hiển thị tất cả các từ
    @GetMapping("/all")
    public List<Word> getAllWords() {
        return wordService.getAllWords();
    }

    // Hiển thị tất cả các từ với phân trang
    @GetMapping("/all-with-pagination")
    public Page<Word> getAllWordsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return wordService.getAllWordsWithPagination(page, size, sortBy, sortDirection);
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

    // Tìm kiếm từ theo keyword với phân trang
    @GetMapping("/search-with-pagination")
    public Page<Word> searchWordsWithPagination(
            @RequestParam("keyword") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return wordService.searchWordsWithPagination(keyword, page, size, sortBy, sortDirection);
    }

    // Lấy tất cả các part of speech
    @GetMapping("/part-of-speech/all")
    public List<Map<String, String>> getAllPartOfSpeech() {
        return wordService.getAllPartOfSpeech();
    }

    // Lọc từ theo từ loại bao gồm cả tiếng Anh và tiếng Việt
    @GetMapping("/get-words-by-part-of-speech-or-vn")
    public List<Word> filterByPartOfSpeech(@RequestParam("keyword") String keyword) {
        return wordService.getWordsByPartOfSpeech(keyword);
    }

    // Lọc từ theo từ loại với phân trang
    @GetMapping("/filter-by-part-of-speech-with-pagination")
    public Page<Word> filterByPartOfSpeechWithPagination(
            @RequestParam("partOfSpeech") String partOfSpeech,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return wordService.getWordsByPartOfSpeechWithPagination(partOfSpeech, page, size, sortBy, sortDirection);
    }

    // Tìm kiếm từ đúng 100%
    @GetMapping("/get-word-by-name")
    public ResponseEntity<?> searchWord(@RequestParam String name) {
        return wordService.findExactWord(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ---------> Từ đây là phần dành cho các bài tập
    // Lấy ngẫu nhiên 1 từ làm flashcard
    @GetMapping("/exercise/flashcard/random" )
    public List<FlashcardDTO> getRandomFlashcard() {
        return wordService.getRandomFlashcard();
    }

    // Bài tập Multiple Choice
    // Lấy câu hỏi
    @GetMapping("/exercise/multiple-choice/questions")
    public WordMCQQuestion getMCQQuestions(@RequestParam(defaultValue = "true") boolean engToVie) {
        return multipleChoiceService.getRandomMCQQuestion(engToVie);
    }

    // Trả lời câu hỏi
    @PostMapping("/exercise/multiple-choice/questions/check")
    public WordMCQResult checkMCQAnswer(@RequestParam("wordId") Long wordId,
                                        @RequestParam("selectedAnswer") String selectedAnswer,
                                        @RequestParam(name = "engToVie",defaultValue = "true") boolean engToVie) {
        return multipleChoiceService.checkAnswer(wordId, selectedAnswer, engToVie);
    }

    // Bài tập matching words
    // Tạo bài tập matching
    @GetMapping("/exercise/matching/questions")
    public WordMatchingQuiz getMatchQuiz() {
        return wordMatchingService.generateMatchQuiz();
    }

    // Trả lời bài tập matching
    @PostMapping("/exercise/matching/questions/check")
    public WordMatchingResult checkMatchQuiz(@RequestBody Map<String, String> userMatches) {
        return wordMatchingService.checkMatchAnswer(userMatches);
    }


    // Bài tập scramble words
    // Lấy câu hỏi và tách chữ ra
    @GetMapping("/exercise/scramble/questions")
    public ScrambleWordQuestion getQuestion() {
        return wordScrambleService.generateScrambleQuestion();
    }


    // Trả lời câu hỏi
    @PostMapping("/exercise/scramble/questions/check")
    public ScrambleWordResult checkAnswer(@RequestBody ScrambleWordAnswer answer) {
        return wordScrambleService.checkAnswer(answer);
    }


    //Nhập - xuất file excel
    // Tải excel mẫu
    @GetMapping("/download/excel-template")
    public ResponseEntity<byte[]> downloadWordTemplate() {
        try {
            byte[] bytes = wordService.generateWordTemplate();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Word_Template.xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Nhập từ file excel
    @PostMapping("/import-from-excel")
    public ResponseEntity<?> importWords(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("File rỗng, vui lòng tải lên file Excel hợp lệ.");
            }

            List<Word> savedWords = wordService.importExcel(file);
            return ResponseEntity.ok("Đã import thành công " + savedWords.size() + " từ vựng.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Lỗi khi import file: " + e.getMessage());
        }
    }
}
