package com.fit.listeningservice.service;

import com.fit.listeningservice.dto.TestSummaryDTO;
import com.fit.listeningservice.dto.quizDTO.request.TestUpdateRequest;
import com.fit.listeningservice.entity.PartContainer;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.repository.PartContainerRepository;
import com.fit.listeningservice.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TestService {
    private final TestRepository testRepository;
    private final PartContainerRepository partContainerRepository;

    // Thêm test mới
    public Test createTest(Test test, Long partId) {
        PartContainer part = partContainerRepository.findById(partId)
                .orElseThrow(() -> new RuntimeException("Part not found"));
        test.setPartContainer(part);
        return testRepository.save(test);
    }

    // Cập nhật test
    public Test updateTest(Long id, TestUpdateRequest request) {
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test not found"));
        if (request.getTestTitle() != null) test.setTestTitle(request.getTestTitle());

        if (request.getPartId() != null) {
            PartContainer part = partContainerRepository.findById(request.getPartId())
                    .orElseThrow(() -> new RuntimeException("Part not found"));
            test.setPartContainer(part);
        }

        return testRepository.save(test);
    }

    // Lấy tất cả test
    public List<Test> getAllTestss() {
        return testRepository.findAll();
    }

    // Lấy test theo id
    public Test getTestById(Long id) {
        return testRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test not found"));
    }

    // Xóa test theo id
    public void deleteTestById(Long id) {
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test not found"));
        testRepository.delete(test);
    }

    // Lấy test theo part
    public List<TestSummaryDTO> getTestSummariesByPart(String part) {
        return testRepository.findTestSummariesByPart(part);
    }
}
