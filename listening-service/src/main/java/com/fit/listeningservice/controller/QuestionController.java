package com.fit.listeningservice.controller;

import com.fit.listeningservice.constant.QuestionLevel;
import com.fit.listeningservice.dto.PartDTO;
import com.fit.listeningservice.dto.QuestionDTO;
import com.fit.listeningservice.entity.Question;
import com.fit.listeningservice.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/listening-service/api/question")
public class QuestionController {
    @Autowired
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

//  Lấy danh sách ngẫu nhiên câu hỏi theo part và số lượng người dùng chọn
    @GetMapping("/random-question-by-part")
    public List<QuestionDTO> getRandomQuestionsByPart(
            @RequestParam("part") String part,
            @RequestParam("limit") int limit
    ){
        return questionService.getRadomQuestions(part, limit);
    }

//  Lấy danh sách ngẫu nhiên câu hỏi theo level, part và số lượng người dùng chọn
    @GetMapping("/random-question-by-level")
    public List<PartDTO> getRandomQuestionsByLevel(
            @RequestParam("questionLevel") QuestionLevel questionLevel,
            @RequestParam("limit") int limit
            ){
        return questionService.getRandomQuestionsByLevel(questionLevel, limit);
    }
}
