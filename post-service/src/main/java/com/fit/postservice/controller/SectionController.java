package com.fit.postservice.controller;

import com.fit.postservice.dto.SectionDTO;
import com.fit.postservice.service.SectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/post-service/api/sections")
@RequiredArgsConstructor
public class SectionController {
    private final SectionService sectionService;

    // Tạo mới Section
    @PostMapping("/create")
    public ResponseEntity<SectionDTO> createSection(@RequestBody SectionDTO dto) {
        return ResponseEntity.ok(sectionService.createSection(dto));
    }

    // Lấy Section theo ID
    @GetMapping("/{id}")
    public ResponseEntity<SectionDTO> getSection(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(sectionService.getSection(id));
    }

    // Lấy tất cả Section theo Post ID
    @GetMapping("/post/{postId}")
    public ResponseEntity<List<SectionDTO>> getSectionsByPost(@PathVariable("postId") UUID postId) {
        return ResponseEntity.ok(sectionService.getSectionsByPostId(postId));
    }

    // Cập nhật Section
    @PutMapping("/update/{id}")
    public ResponseEntity<SectionDTO> updateSection(@PathVariable("id") UUID id, @RequestBody SectionDTO dto) {
        return ResponseEntity.ok(sectionService.updateSection(id, dto));
    }

    // Xoá Section
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteSection(@PathVariable("id") UUID id) {
        sectionService.deleteSection(id);
        return ResponseEntity.noContent().build();
    }
}
