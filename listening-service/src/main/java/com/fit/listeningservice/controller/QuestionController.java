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
    ){
        return questionService.getRandomQuestions(part, limit);
    }

    //Lấy danh sách ngẫu nhiên câu hỏi theo level và số lượng người dùng chọn, chia đều các part
    @GetMapping("/random-question-by-level")
    public List<PartDTO> getRandomQuestionsByLevel(
            @RequestParam("questionLevel") QuestionLevel questionLevel,
            @RequestParam("limit") int limit
            ){
        return questionService.getRandomQuestionsByLevel(questionLevel, limit);
    }

    //Tạo gợi ý đáp án cho câu hỏi đang làm thông minh, dựa vào câu hỏi, đáp án và script
    @GetMapping("/get-hint-by-questionId")
    public Map<String, String> getHint(@RequestParam("questionId") Long questionId){
        String hint = questionService.getHintForQuestion(questionId);
        return Map.of("questionId", questionId.toString(), "hint", hint);
    }
}
