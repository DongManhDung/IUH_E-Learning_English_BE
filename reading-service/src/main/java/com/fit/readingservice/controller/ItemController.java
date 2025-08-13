package com.fit.readingservice.controller;

import com.fit.readingservice.constant.QuestionLevel;
import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.dto.ItemDTO;
import com.fit.readingservice.dto.QuestionDTO;
import com.fit.readingservice.entity.Item;
import com.fit.readingservice.entity.Questions;
import com.fit.readingservice.service.ItemService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Array;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reading_service/api/items")
public class ItemController {

    @Autowired
    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // Lấy hết
    @GetMapping
    public List<ItemDTO> getAllItems(){
        return itemService.getAllItems();
    }

    // Lấy 33 câu theo mỗi section, tổng hợp lại thành 99 câu của 3 section (Giống tạo bài tập)
    @GetMapping("/random-by-each-section")
    public Map<String, List<ItemDTO>> getRandomQuestionsBySectionTitle(){
        return itemService.getRandomQuestionsBySectionTitle();
    }

    // Lấy ngẫu nhiên 50 câu bao gồm all section theo level người dùng chọn
    @GetMapping("/random-by-level")
    public List<Object> getRandomQuestionsByLevel(@RequestParam("level") QuestionLevel questionLevel) {
        return itemService.getRandomQuestionsByLevel(questionLevel);
    }

    // Lấy câu hỏi theo section người dùng chọn, và số lượng người dùng muốn luyện
    @GetMapping("/random-by-section-and-quantity")
    public List<Object> getRandomQuestionsBySection(
            @RequestParam("sectionTitle") SectionTitle sectionTitle,
            @RequestParam("count") int count){
        return itemService.getRandomQuestionsBySection(sectionTitle, count);
    }

    // Lấy ngẫu nhiên 30 câu hỏi dựa trên section và level người dùng chọn
    @GetMapping("/random-by-section-and-level")
    public List<Object> getRandomBySectionAndLevel(
            @RequestParam("sectionTitle") SectionTitle sectionTitle,
            @RequestParam("questionLevel") QuestionLevel questionLevel
    ){
       return itemService.getRandomQuestionsBySectionAndLevel(sectionTitle, questionLevel);
    }
}
