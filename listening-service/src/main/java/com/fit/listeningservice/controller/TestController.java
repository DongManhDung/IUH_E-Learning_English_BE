package com.fit.listeningservice.controller;

import com.fit.listeningservice.dto.TestSummaryDTO;
import com.fit.listeningservice.dto.quizDTO.request.TestUpdateRequest;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("listening-service/api/test")
@RequiredArgsConstructor
public class TestController {
    private final TestService testService;
    // Hiển thị các test
    @GetMapping("/all")
    public List<Test> getAllTests() {
        return testService.getAllTestss();
    }

    // Thêm test mới
    @PostMapping("/create")
    public Test createTest(@RequestBody Test test, @RequestParam("partId") Long partId) {
        return testService.createTest(test, partId);
    }

    // Hiển thị test theo id
    @GetMapping("/{id}")
    public Test getTestById(@PathVariable("id") Long id) {
        return testService.getTestById(id);
    }

    // Cập nhật test
    @PutMapping("/{id}")
    public Test updateTest(@PathVariable("id") Long id, @RequestBody TestUpdateRequest request) {
        return testService.updateTest(id, request);
    }

    // Xóa test theo id
    @DeleteMapping("/{id}")
    public void deleteTestById(@PathVariable("id") Long id) {
        testService.deleteTestById(id);
    }

    // Lấy test theo part
    @GetMapping("/by-part")
    public List<TestSummaryDTO> getTestsByPart(@RequestParam("part") String part) {
        return testService.getTestSummariesByPart(part);
    }

}
