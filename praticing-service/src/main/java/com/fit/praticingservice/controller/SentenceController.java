package com.fit.praticingservice.controller;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.dto.FillInBlankQuestionDTO;
import com.fit.praticingservice.dto.MultipleChoiceDTO;
import com.fit.praticingservice.dto.request.SentenceRequest;
import com.fit.praticingservice.dto.request.exercise.*;
import com.fit.praticingservice.dto.response.exercise.FillInBlankResponse;
import com.fit.praticingservice.dto.response.exercise.MultipleChoiceResponse;
import com.fit.praticingservice.dto.response.exercise.WordOrderCheckResponse;
import com.fit.praticingservice.dto.response.exercise.WordOrderHintResponse;
import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.service.sentence.SentenceService;
import com.fit.praticingservice.service.sentence.exercise.*;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/praticing-service/api/sentence")
@RequiredArgsConstructor
public class SentenceController {
    private final SentenceService sentenceService;

    // Chèn service FillInBlankService
    private final FillInBlankService fillInBlankService;

    // Chèn service MatchingService
    private final MatchingService matchingService;

    // Chèn service MultipleChoiceService
    private final MultipleChoiceService multipleChoiceService;

    // Chèn service WordOrderService
    private final WordOrderService wordOrderService;

    // Chèn service TranslationService
    private final TranslationService translationService;

    // Lấy tất cả các câu
    @GetMapping("/all")
    private List<Sentence> getAllSentences() {
        return sentenceService.getAllSentences();
    }

    // Lấy tất cả các câu với phân trang
    @GetMapping("/all-with-pagination")
    public Page<Sentence> getAllSentencesWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return sentenceService.getAllSentencesWithPagination(page, size, sortBy, sortDirection);
    }

    // Lấy câu theo ID
    @GetMapping("/{id}")
    private Sentence getSentenceById(@PathVariable("id") Long id) {
        return sentenceService.getSentenceById(id);
    }

    // Update câu
    @PutMapping("/update/{id}")
    private Sentence updateSentence(@PathVariable("id") Long id,@RequestBody SentenceRequest sentenceRequest) {
        return sentenceService.updateSentence(id, sentenceRequest);
    }

    // Xóa câu
    @DeleteMapping("/delete/{id}")
    private void deleteSentence(@PathVariable("id") Long id) {
        sentenceService.deleteSentence(id);
    }

    // Lấy các giá trị enum level
    @GetMapping("/get-all-levels")
    public List<String> getAllLevels() {
        return sentenceService.getAllLevels();
    }

    // Thêm câu mới
    @PostMapping("/add")
    public Sentence addSentence(@RequestBody SentenceRequest sentenceRequest) {
        return sentenceService.addSentence(sentenceRequest);
    }

    // Lấy câu ngẫu nhiên theo level
    @GetMapping("/get-random-sentence-by-level-and-limit")
    public List<Sentence> getRandomSentenceByLevel(@RequestParam("level") Level level, @RequestParam("limit") int limit) {
        return sentenceService.getRandomSentenceByLevel(level, limit);
    }

    // Lấy ngẫu nhiên 1 câu theo topic người dùng chọn
    @GetMapping("/get-random-sentence-by-topic")
    public Sentence getRandomSentenceByTopic(@RequestParam("topic") String topic) {
        return sentenceService.getRandomSentenceByTopic(topic);
    }

    // Tìm kiếm từ và lọc theo level
    @GetMapping("/search-sentences-by-level-and-keyword")
    public List<Sentence> searchSentencesByLevelAndKeyword(@RequestParam(value = "level", required = false) Level level,
                                          @RequestParam(value = "keyword", defaultValue = "") String keyword) {
        return sentenceService.searchSentences(level, keyword);
    }

    // Tìm kiếm câu theo keyword với phân trang
    @GetMapping("/search-by-keyword-with-pagination")
    public Page<Sentence> searchByKeywordWithPagination(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return sentenceService.searchSentencesByKeywordWithPagination(keyword, page, size, sortBy, sortDirection);
    }

    // Lọc câu theo level với phân trang
    @GetMapping("/filter-by-level-with-pagination")
    public Page<Sentence> filterByLevelWithPagination(
            @RequestParam Level level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return sentenceService.getSentencesByLevelWithPagination(level, page, size, sortBy, sortDirection);
    }

    // Tự động gom sentence thành 1 bản đồ topic
    @GetMapping("/get-sentences-by-topic")
    public List<Sentence> getSentencesByTopic(@RequestParam String topic) {
        return sentenceService.getSentencesByTopic(topic);
    }

    // Lấy câu theo topic với phân trang
    @GetMapping("/get-sentences-by-topic-with-pagination")
    public Page<Sentence> getSentencesByTopicWithPagination(
            @RequestParam String topic,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return sentenceService.getSentencesByTopicWithPagination(topic, page, size, sortBy, sortDirection);
    }

    // Lấy tất cả các topic
    @GetMapping("/get-all-topics")
    public Set<String> getAllTopics() {
        return sentenceService.getAllTopics();
    }


    // Bài tập: Fill-in-the-blank
    // Lấy câu fill-in-blank ngẫu nhiên
    @GetMapping("/exercise/fill-in-the-blank/random-one")
    public FillInBlankQuestionDTO getFillInBlank() {
        return fillInBlankService.getRandomFillInBlank();
    }
    // Lấy câu fill-in-the-blank theo id câu
    @GetMapping("/exercise/fill-in-the-blank/by-sentence-id")
    public FillInBlankQuestionDTO getFillInBlankBySentenceId(@RequestParam Long sentenceId) {
        return fillInBlankService.getFillInBlankBySentenceId(sentenceId);
    }

    // Check đáp án (user chỉ gửi các từ bị blank)
    @PostMapping("/exercise/fill-in-the-blank/check")
    public FillInBlankResponse checkUserAnswer(@RequestBody FillInBlankRequest fillInBlankRequest) {
        return fillInBlankService.checkUserAnswer(fillInBlankRequest);
    }


    // Bài tập: Matching (ghép đôi)
    // Hàm tạo bài tập ghép đôi với n câu
    @GetMapping("/exercise/matching")
    public Map<String, List<String>> getMatchingExercise(
            @RequestParam(defaultValue = "5") int numSentences
    ) {
        return matchingService.generateMatchingExercise(numSentences);
    }

    // Check kết quả ghép đôi
    @PostMapping("/exercise/matching/check")
    public Map<String, Object> checkMatching(@RequestBody List<Map<String, String>> userPairs) {
        return matchingService.checkMatchingResult(userPairs);
    }


    // Bài tập: Multiple Choice Questions (MCQ)
    // Tạo danh sách câu hỏi trắc nghiệm ngẫu nhiên
    @GetMapping("/exercise/multiple-choice")
    public MultipleChoiceDTO generateMCQ() {
        return multipleChoiceService.generateRandomMCQ();
    }

    // Phương thức tạo câu hỏi trắc nghiệm ngẫu nhiên duy nhất theo id
    @GetMapping("/exercise/multiple-choice/by-sentence-id")
    public MultipleChoiceDTO generateMCQBySentenceId(@RequestParam Long sentenceId) {
        return multipleChoiceService.generateMCQBySentenceId(sentenceId);
    }

    // Check đáp án trắc nghiệm
    @PostMapping("/exercise/multiple-choice/check")
    public MultipleChoiceResponse checkAnswer(@RequestBody MultipleChoiceRequest request) {
        return multipleChoiceService.checkAnswer(request.getMultipleChoiceDTO(), request.getSelectedAnswer());
    }


    // Bài tập: Sắp xêp từ (Word Order)
    // Vẫn phải dùng request getAllTopics trong SentenceService trước để lấy các topic cho người dùng trước khi thực thi request này
    @GetMapping("/exercise/word-order/random")
    public Map<String, Object> getWordOrderExercise() {
        return wordOrderService.generateRandomWordOrderExercise();
    }

    // Tạo bài tập sắp xếp từ duy nhất theo id
    @GetMapping("/exercise/word-order/by-sentence-id")
    public Map<String, Object> getWordOrderExerciseBySentenceId(@RequestParam Long sentenceId) {
        return wordOrderService.generateWordOrderExerciseBySentenceId(sentenceId);
    }

    // Check đáp án sắp xếp từ
    @PostMapping("/exercise/word-order/check")
    public WordOrderCheckResponse checkWordOrder(@RequestBody WordOrderRequest request) {
        return wordOrderService.checkWordOrderAnswer(request.getSentenceId(), request.getUserAnswer());
    }

    //Tạo gợi ý sắp xếp từ - có dùng redis cache
    /* Mục đich redis là: lưu trạng thái các từ đã được gợi ý, cập nhật các từ còn lại, userAnswer hiện tại trong quá trình làm
     * Hỗ trợ reset lại trực tiếp - resetHint() */
    @PostMapping("/exercise/word-order/hint")
    public WordOrderHintResponse getHint(@RequestBody WordOrderHintRequest request) {
        return wordOrderService.getHint(request);
    }

    // Reset gợi ý sắp xếp từ - giải phóng redis
    @PostMapping("/exercise/word-order/reset-hint")
    public ResponseEntity<Void> resetHint(@RequestParam Long sentenceId) {
        wordOrderService.resetHint(sentenceId);
        return ResponseEntity.ok().build();
    }


    // Bài tập: Dịch câu (Translation)
    // Tạo bài tập dịch câu từ topic đã chọn, từ tiếng Anh sang tiếng Việt hoặc ngược lại
    // Vẫn phải dùng request getAllTopics trong SentenceService trước để lấy các topic cho người dùng trước khi thực thi request này
    @GetMapping("/exercise/translation/by-topic")
    public Map<String, Object> generateTranslationExercise() {
        return translationService.generateRandomTranslationExercise();
    }

    // Tạo bài tập dịch câu từ topic theo id và direction
    @GetMapping("/exercise/translation/by-sentence-id")
    public Map<String, Object> generateTranslationExerciseById(
            @RequestParam Long sentenceId) {
        return translationService.generateTranslationExerciseById(sentenceId);
    }

    // Kiểm tra đáp án dịch câu
    @PostMapping("/exercise/translation/check")
    public ResponseEntity<Map<String, Object>> checkTranslation(
            @RequestBody TranslationCheckRequest request) {

        Map<String, Object> result = translationService.checkTranslationAnswer(
                request.getSentenceId(),
                request.getUserAnswer(),
                request.getDirection()
        );
        return ResponseEntity.ok(result);
    }

    // Tải excel template
    @GetMapping("/download-excel-template")
    public void downloadSampleExcel(HttpServletResponse response) throws IOException {
        sentenceService.exportSampleExcel(response);
    }

    // Import file excel
    @PostMapping("/import-excel")
    public ResponseEntity<List<Sentence>> importExcel(@RequestParam("file") MultipartFile file) {
        try {
            List<Sentence> savedSentences = sentenceService.importFromExcel(file);
            return ResponseEntity.ok(savedSentences);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

}
