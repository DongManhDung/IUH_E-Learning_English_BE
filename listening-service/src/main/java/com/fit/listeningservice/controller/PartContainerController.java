package com.fit.listeningservice.controller;

import com.fit.listeningservice.dto.quizDTO.PartContainerDTO;
import com.fit.listeningservice.dto.quizDTO.request.PartUpdateRequest;
import com.fit.listeningservice.entity.PartContainer;
import com.fit.listeningservice.service.PartContainerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

    // Cập nhật theo id
    @PutMapping("/{id}")
    public PartContainer updatePart(@PathVariable Long id,
                                    @RequestBody PartUpdateRequest request) {
        return partContainerService.updatePart(id, request);
    }

    // Tìm kiếm theo id
    @GetMapping("/{id}")
    public PartContainerDTO getPartById(@PathVariable Long id) {
        return partContainerService.getPartById(id);
    }

    // Xóa theo id
    @DeleteMapping("/{id}")
    public void deletePart(@PathVariable Long id) {
        partContainerService.deletePart(id);
    }
}
