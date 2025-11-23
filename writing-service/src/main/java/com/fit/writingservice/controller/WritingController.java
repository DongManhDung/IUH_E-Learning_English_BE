package com.fit.writingservice.controller;

import com.fit.writingservice.constant.Level;
import com.fit.writingservice.dto.WritingDTO;
import com.fit.writingservice.dto.WritingPrepareForAIDTO;
import com.fit.writingservice.entity.Writing;
import com.fit.writingservice.service.WritingService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/writing-service/api/writing")
@RequiredArgsConstructor
public class WritingController {
    private final WritingService writingService;

    // Hiển thị tất cả các bài viết
    @GetMapping("/all")
    public List<Writing> getAllWritings() {
        return writingService.getAllWritings();
    }

    // Hiển thị toàn bộ bài viết có phân trang
    @GetMapping("/get-all-writings-with-pagination")
    public ResponseEntity<Page<Writing>> getAllWritingsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Writing> result = writingService.getAllWritingsPageable(page, size);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/get-writings-by-level-with-pagination")
    public ResponseEntity<Page<Writing>> getAllLevelPagination(
            @RequestParam String level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        Level enumLevel = Arrays.stream(Level.values())
                .filter(l -> l.getDisplayName().equalsIgnoreCase(level))
                .findFirst()
                .orElse(null);
        Page<Writing> result= writingService.getByLevelPageable(enumLevel,page,size);
        return  ResponseEntity.ok(result);
    }
    // Tìm kiếm bài viết theo ID
    @GetMapping("/{id}")
    public Writing getWritingById(@PathVariable("id") Long id) {
        return writingService.getWritingById(id).orElse(null);
    }

    // Tạo mới một bài viết dùng WritingDTO
    @PostMapping("/create")
    public Writing createWriting(WritingDTO writingDTO) {
        return writingService.createWriting(writingDTO);
    }

    // Cập nhật một bài viết dùng WritingDTO
    @PutMapping("/update")
    public Writing updateWriting(@RequestParam("id") Long id,@RequestBody WritingDTO writingDTO) {
        return writingService.updateWriting(id, writingDTO).orElse(null);
    }

    // Xóa một bài viết theo ID
    @DeleteMapping("/delete")
    public boolean deleteWriting(@RequestParam("id") Long id) {
        return writingService.deleteWriting(id);
    }

    // Tải file excel mẫu
    @GetMapping("/download-excel-template")
    public ResponseEntity<InputStreamResource> downloadTemplate() throws IOException {
        ByteArrayInputStream in = writingService.generateTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=writing_template.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(in));
    }

    // Import excel vào database
    @PostMapping("/upload-excel-template")
    public ResponseEntity<List<Writing>> importExcel(@RequestParam("file") MultipartFile file) throws IOException {
        List<Writing> imported = writingService.importFromExcel(file);
        return ResponseEntity.ok(imported);
    }

    // Lấy các level enum
    @GetMapping("/get-all-levels")
    public List<String> getLevels() {
        return Arrays.stream(Level.values())
                .map(Level::getDisplayName)
                .toList();
    }

    // Lấy các bài viết theo level
    @GetMapping("/get-writings-by-level")
    public ResponseEntity<?> getWritings(@RequestParam(required = false) String level) {
        if (level != null) {
            Level enumLevel = Arrays.stream(Level.values())
                    .filter(l -> l.getDisplayName().equalsIgnoreCase(level))
                    .findFirst()
                    .orElse(null);

            if (enumLevel == null) {
                return ResponseEntity.badRequest()
                        .body("Invalid level. Please use one of: Beginner, Intermediate, Advanced");
            }

            return ResponseEntity.ok(writingService.getByLevel(enumLevel));
        }
        return ResponseEntity.ok(writingService.getAllWritings());
    }

    // Tìm kiếm bài viết theo từ khóa trong title hoặc requirement
    @GetMapping("/search-writings-by-keyword")
    public List<Writing> searchWriting(@RequestParam("keyword") String keyword) {
        return writingService.searchWriting(keyword);
    }

    // Lấy ngẫu nhiên một bài viết theo level
    @GetMapping("/get-random-writing-by-level")
    public Writing getRandomWriting(@RequestParam("level") String level) {
        Writing writing = writingService.getRandomWritingByLevel(level);
        if (writing == null) {
            throw new RuntimeException("No writing found for level: " + level);
        }
        return writing;
    }

    // Gom dữ liệu bài Writing và nội dung người viết để gửi cho AI
    @PostMapping("/prepare-writing-for-ai")
    public WritingPrepareForAIDTO prepareForAI(@RequestParam("writingId") Long writingId,
                                               @RequestBody String userContent) {
        Optional<Writing> optionalWriting = writingService.getWritingById(writingId);
        if (optionalWriting.isEmpty()) {
            throw new RuntimeException("Writing with id " + writingId + " not found");
        }

        Writing writing = optionalWriting.get();

        // Gom dữ liệu gửi cho AI
        return writingService.prepareWritingForAI(writing, userContent);
    }

    

}
