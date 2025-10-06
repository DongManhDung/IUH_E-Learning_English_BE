package com.fit.listeningservice.controller;

import com.fit.listeningservice.constant.QuestionLevel;
import com.fit.listeningservice.dto.PartDTO;
import com.fit.listeningservice.dto.QuestionDTO;
import com.fit.listeningservice.dto.quizDTO.request.QuestionUpdateRequest;
import com.fit.listeningservice.entity.Question;
import com.fit.listeningservice.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/listening-service/api/question")
@RequiredArgsConstructor
public class QuestionController {
    @Autowired
    private final QuestionService questionService;

    //Lấy danh sách ngẫu nhiên câu hỏi theo part và số lượng người dùng chọn
    @GetMapping("/random-question-by-part")
    public Object getRandomQuestionsByPart(
            @RequestParam("part") String part,
            @RequestParam("limit") int limit
    ) {
        return questionService.getRandomQuestions(part, limit);
    }

    // Chức năng này dành cho khách, giới hạn 15 câu để test
    // Lấy danh sách toàn bộ câu hỏi theo level, part, test của người dùng chọn
    @GetMapping("/by-level-part-test/guest")
    public Object getQuestionsByLevelAndPartGuest(
            @RequestParam("level") QuestionLevel level,
            @RequestParam("part") String part,
            @RequestParam(value = "limit", required = false, defaultValue = "15") int limit
    ) {
        return questionService.getQuestionsByLevelAndPartGuest(level, part, limit);
    }

    // Dành cho user đã đăng ký, không giới hạn số lượng câu hỏi
    // Lấy danh sách toàn bộ câu hỏi theo level, part, test của người dùng chọn
    @GetMapping("/by-level-part-test/learner")
    public Object getAllQuestionsByLevelAndPartAndTest(
            @RequestParam("level") QuestionLevel level,
            @RequestParam("part") String part,
            @RequestParam("testId") Long testId
    ) {
        return questionService.getAllQuestionsByLevelAndPartAndTest(level, part, testId);
    }

    // Dành cho học viên đã đăng ký
    // Lấy tất cả các question theo part name
    @GetMapping("/by-part/learner")
    public List<QuestionDTO> getQuestionsByPart(@RequestParam("part") String part) {
        return questionService.getAllQuestionsByPart(part);
    }

    // Dành cho học viên đã đăng ký
    // Lấy tất cả các question theo part name và testId
    @GetMapping("/by-part-and-test/learner")
    public List<QuestionDTO> getQuestionsByPartAndTest(
            @RequestParam("part") String part,
            @RequestParam("testId") Long testId
    ) {
        return questionService.getAllQuestionsByPartAndTest(part, testId);
    }

    //Lấy danh sách ngẫu nhiên câu hỏi theo level và số lượng người dùng chọn, chia đều các part
    @GetMapping("/random-question-by-level")
    public List<PartDTO> getRandomQuestionsByLevel(
            @RequestParam("questionLevel") QuestionLevel questionLevel,
            @RequestParam("limit") int limit
    ) {
        return questionService.getRandomQuestionsByLevel(questionLevel, limit);
    }

    //Tạo gợi ý đáp án cho câu hỏi đang làm thông minh, dựa vào câu hỏi, đáp án và script
    @GetMapping("/get-hint-by-questionId")
    public Map<String, String> getHint(@RequestParam("questionId") Long questionId) {
        // Lấy dữ liệu câu hỏi từ service
        var question = questionService.findById(questionId);

        // Truyền dữ liệu sang OpenAIClient để sinh gợi ý
        String hint = questionService.generateHint(
                question.getTranscript(),
                question.getImageUrl(),
                question.getAudioUrl()
        );

        return Map.of(
                "questionId", questionId.toString(),
                "hint", hint
        );
    }


    //Gợi ý các từ vựng quan trọng của 1 questionId nào đó
    @GetMapping("/important-words-by-questionId")
    public Map<String, Object> getImportantWords(@RequestParam("questionId") Long questionId) {
        List<String> words = questionService.getImportantWords(questionId);
        return Map.of(
                "questionId", questionId,
                "importantWords", words
        );
    }

    // Tìm 1 question by id
    @GetMapping("/{id}")
    public QuestionDTO getQuestionById(@PathVariable Long id) {
        return questionService.getQuestionById(id);
    }

    // Chỉnh sửa 1 question
    @PutMapping("/{id}")
    public QuestionDTO updateQuestion(@PathVariable Long id,
                                      @RequestBody QuestionUpdateRequest request) {
        return questionService.updateQuestion(id, request);
    }

    // Xóa 1 question
    @DeleteMapping("/{id}")
    public void deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
    }

    // Lấy tất cả question
    @GetMapping("/all")
    public List<QuestionDTO> getAllQuestions() {
        return questionService.getAllQuestions();
    }

}
