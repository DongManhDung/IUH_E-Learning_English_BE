package com.fit.readingservice.controller.quiz;

import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.dto.quiz.QuestionRandomDTO;
import com.fit.readingservice.dto.quiz.request.AnswerRequestDTO;
import com.fit.readingservice.dto.quiz.request.AnswerResponseDTO;
import com.fit.readingservice.service.quiz.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reading_service/api/quiz")
@RequiredArgsConstructor
public class QuizController {
    private final QuizService quizService;

    // Lấy câu hỏi ngẫu nhiên theo part
    @GetMapping("/random-question-by-part")
    public List<QuestionRandomDTO> getRandomQuestion(@RequestParam("part") SectionTitle sectionTitle){
        return quizService.getRandomQuestionByPart(sectionTitle);
    }

    // Submit đáp án -> hiển thị kết quả đáp án
    @PostMapping("/sumit-answer")
    public ResponseEntity<AnswerResponseDTO> submitAnswer(@RequestBody AnswerRequestDTO answerRequestDTO){
        AnswerResponseDTO answerResponseDTO = quizService.checkAnswer(answerRequestDTO);
        return ResponseEntity.ok(answerResponseDTO);
    }
}
