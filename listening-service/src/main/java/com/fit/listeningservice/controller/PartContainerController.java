package com.fit.listeningservice.controller;

import com.fit.listeningservice.dto.quizDTO.PartContainerDTO;
import com.fit.listeningservice.service.PartContainerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/listening-service/api/part-container")
@RequiredArgsConstructor
public class PartContainerController {
    private final PartContainerService partContainerService;

    // Get all
    @GetMapping("/all")
    public List<PartContainerDTO> getAllPartsDetail() {
        return partContainerService.getAllPartsDetail();
    }
}
