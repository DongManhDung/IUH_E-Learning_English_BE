package com.fit.listeningservice.service;

import com.fit.listeningservice.dto.quizDTO.request.TestUpdateRequest;
import com.fit.listeningservice.entity.PartContainer;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.repository.PartContainerRepository;
import com.fit.listeningservice.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TestService {
    private final TestRepository testRepository;
    private final PartContainerRepository partContainerRepository;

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
}
