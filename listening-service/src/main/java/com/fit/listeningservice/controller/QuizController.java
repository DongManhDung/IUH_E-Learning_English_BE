package com.fit.listeningservice.controller;

import com.fit.listeningservice.dto.quizDTO.QuizQuestionDTO;
import com.fit.listeningservice.dto.quizDTO.request.QuizAnswerRequest;
import com.fit.listeningservice.dto.quizDTO.response.QuizAnswerResponse;
import com.fit.listeningservice.service.quiz.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/listening-service/api/quiz")
@RequiredArgsConstructor
public class QuizController {
    private final QuizService quizService;

    @GetMapping("/question/random")
    public List<QuizQuestionDTO> getRandomQuestion(@RequestParam("part") String part){
        return quizService.getRandomQuestion(part);
    }

    @PostMapping("/answer")
    public QuizAnswerResponse checkAnswer(@RequestBody QuizAnswerRequest quizAnswerRequest){
        return quizService.checkAnswer(quizAnswerRequest);
    }
}
