package com.fit.speakingservice.controller;

import com.fit.speakingservice.constant.Level;
import com.fit.speakingservice.constant.QuestionType;
import com.fit.speakingservice.entity.ToeicSpeaking;
import com.fit.speakingservice.service.ExcelService;
import com.fit.speakingservice.service.ToeicSpeakingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/speaking-service/api/toeic-speaking")
@RequiredArgsConstructor
public class ToeicSpeakingController {
    private final ToeicSpeakingService toeicSpeakingService;
    private final ExcelService excelService;

    @GetMapping("/all")
    public ResponseEntity<List<ToeicSpeaking>> getAll() {
        return ResponseEntity.ok(toeicSpeakingService.getAll());
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<ToeicSpeaking>> getAllWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        Sort.Direction direction = sortDirection.equalsIgnoreCase("DESC") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        return ResponseEntity.ok(toeicSpeakingService.getAllWithPagination(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ToeicSpeaking> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(toeicSpeakingService.getById(id));
    }

    @PostMapping("/create")
    public ResponseEntity<ToeicSpeaking> create(@RequestBody ToeicSpeaking speaking) {
        return ResponseEntity.ok(toeicSpeakingService.create(speaking));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ToeicSpeaking> update(@PathVariable("id") Long id, @RequestBody ToeicSpeaking speaking) {
        return ResponseEntity.ok(toeicSpeakingService.update(id, speaking));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        toeicSpeakingService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/question-types")
    public ResponseEntity<List<Map<String, String>>> getQuestionContents() {
        List<Map<String, String>> list = Arrays.stream(QuestionType.values())
                .map(q -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("name", q.name());
                    map.put("label", q.getContent());
                    return map;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    // Phương thức lấy ngẫu nhiên một câu hỏi theo QuestionType
    @GetMapping("/random-by-question-type")
    public ResponseEntity<ToeicSpeaking> getRandomByType(@RequestParam("type") QuestionType type) {
        return ResponseEntity.ok(toeicSpeakingService.getRandomByType(type));
    }

    // Phương thức lọc TOEIC speaking theo QuestionType với phân trang
    @GetMapping("/by-question-type")
    public ResponseEntity<Page<ToeicSpeaking>> getByQuestionTypeWithPagination(
            @RequestParam("type") QuestionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        Sort.Direction direction = sortDirection.equalsIgnoreCase("DESC") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        return ResponseEntity.ok(toeicSpeakingService.getByQuestionTypeWithPagination(type, pageable));
    }

    // Phương thức tìm kiếm theo keyword trong questionContent với phân trang
    @GetMapping("/search")
    public ResponseEntity<Page<ToeicSpeaking>> searchByKeyword(
            @RequestParam("keyword") String keyword,
            @RequestParam(value = "type", required = false) QuestionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        Sort.Direction direction = sortDirection.equalsIgnoreCase("DESC") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        if (type != null) {
            return ResponseEntity.ok(toeicSpeakingService.searchByKeywordAndType(keyword, type, pageable));
        }
        return ResponseEntity.ok(toeicSpeakingService.searchByKeyword(keyword, pageable));
    }

    // Phương thức lọc TOEIC speaking theo Level với phân trang
    @GetMapping("/by-level")
    public ResponseEntity<Page<ToeicSpeaking>> getByLevelWithPagination(
            @RequestParam("level") Level level,
            @RequestParam(value = "type", required = false) QuestionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        Sort.Direction direction = sortDirection.equalsIgnoreCase("DESC") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        if (type != null) {
            return ResponseEntity.ok(toeicSpeakingService.getByLevelAndTypeWithPagination(level, type, pageable));
        }
        return ResponseEntity.ok(toeicSpeakingService.getByLevelWithPagination(level, pageable));
    }

    // Phương thức chấm điểm phần thi nói của thí sinh gọi sang OpenAIService
    @PostMapping(value = "/evaluate-speaking", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> evaluateSpeaking(
            @RequestParam Long questionId,
            @RequestPart("audioFile") MultipartFile audioFile) {

        if (audioFile.isEmpty()) {
            throw new RuntimeException("File audio không được trống");
        }

        // Log file để debug
        String contentType = audioFile.getContentType();
        String filename = audioFile.getOriginalFilename();
        System.out.println("Upload from client => contentType: " + contentType + ", filename: " + filename);

        // Validate MIME type
        if (contentType != null && !(contentType.startsWith("audio/") || contentType.startsWith("video/"))) {
            throw new RuntimeException("Chỉ hỗ trợ file âm thanh/video có audio track");
        }

        // Validate phần mở rộng
        if (filename != null && !(filename.endsWith(".mp3") || filename.endsWith(".wav")
                || filename.endsWith(".m4a") || filename.endsWith(".aac")
                || filename.endsWith(".ogg") || filename.endsWith(".webm")
                || filename.endsWith(".mp4") || filename.endsWith(".3gp")
                || filename.endsWith(".caf"))) {
            throw new RuntimeException("Định dạng file không hợp lệ. Hỗ trợ: mp3, wav, m4a, aac, ogg, webm, mp4, 3gp, caf");
        }

        String result = toeicSpeakingService.evaluateSpeaking(questionId, audioFile);
        return ResponseEntity.ok(result);
    }

    // Tải xuống file Excel mẫu
    @GetMapping("/download-template")
    public ResponseEntity<byte[]> downloadExcelTemplate() {
        try {
            byte[] excelBytes = excelService.generateExcelTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "TOEIC_Speaking_Template.xlsx");
            headers.setContentLength(excelBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelBytes);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi tạo file Excel mẫu: " + e.getMessage());
        }
    }

    // Import dữ liệu từ file Excel
    @PostMapping(value = "/import-excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> importFromExcel(
            @RequestPart("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            throw new RuntimeException("File Excel không được để trống");
        }

        // Validate file extension
        String filename = file.getOriginalFilename();
        if (filename == null || !(filename.endsWith(".xlsx") || filename.endsWith(".xls"))) {
            throw new RuntimeException("File phải có định dạng Excel (.xlsx hoặc .xls)");
        }

        try {
            List<ToeicSpeaking> importedData = excelService.importFromExcel(file);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Import thành công " + importedData.size() + " câu hỏi");
            response.put("totalImported", importedData.size());
            response.put("data", importedData);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi import file Excel: " + e.getMessage());
        }
    }
}
