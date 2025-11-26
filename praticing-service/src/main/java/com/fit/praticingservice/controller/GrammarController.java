package com.fit.praticingservice.controller;

import com.fit.praticingservice.constant.GrammarCategory;
import com.fit.praticingservice.dto.request.GrammarRequest;
import com.fit.praticingservice.entity.Grammar;
import com.fit.praticingservice.service.grammar.GrammarService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/praticing-service/api/grammar")
@RequiredArgsConstructor
public class GrammarController {

    private final GrammarService grammarService;

    // Lấy tất cả ngữ pháp
    @GetMapping("/all")
    public List<Grammar> getAll() {
        return grammarService.getAllGrammar();
    }

    // Lấy tất cả ngữ pháp với phân trang
    @GetMapping("/all-with-pagination")
    public Page<Grammar> getAllWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return grammarService.getAllGrammarWithPagination(page, size, sortBy, sortDirection);
    }

    // Lấy ngữ pháp theo ID
    @GetMapping("/{id}")
    public Grammar getById(@PathVariable("id") Long id) {
        return grammarService.getGrammarById(id);
    }

    // Tạo mới ngữ pháp
    @PostMapping("/create")
    public Grammar create(@RequestBody GrammarRequest grammarRequest) {
        return grammarService.createGrammar(grammarRequest);
    }

    // Cập nhật ngữ pháp
    @PutMapping("/update/{id}")
    public Grammar update(@PathVariable("id") Long id, @RequestBody GrammarRequest grammarRequest) {
        return grammarService.updateGrammar(id, grammarRequest);
    }

    // Xóa ngữ pháp
    @DeleteMapping("/delete/{id}")
    public void delete(@PathVariable("id") Long id) {
        grammarService.deleteGrammar(id);
    }

    // Tìm kiếm ngữ pháp theo từ khóa
    @GetMapping("/search")
    public List<Grammar> search(@RequestParam("keyword") String keyword) {
        return grammarService.searchGrammarByKeyword(keyword);
    }

    // Tìm kiếm ngữ pháp theo từ khóa với phân trang
    @GetMapping("/search-with-pagination")
    public Page<Grammar> searchWithPagination(
            @RequestParam("keyword") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return grammarService.searchGrammarByKeywordWithPagination(keyword, page, size, sortBy, sortDirection);
    }

    // Phân loại theo grammarCategory
    @GetMapping("/get-grammar-by-category")
    public List<Grammar> getByCategory(@RequestParam("category") String category) {
        return grammarService.getGrammarByCategory(category);
    }

    // Lọc ngữ pháp theo category với phân trang
    @GetMapping("/get-grammar-by-category-with-pagination")
    public Page<Grammar> getByCategoryWithPagination(
            @RequestParam("category") String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return grammarService.getGrammarByCategoryWithPagination(category, page, size, sortBy, sortDirection);
    }

    //Lấy các dữ liệu grammarCategory có trong enum GrammarCategory
    @GetMapping("/get-all-grammar-categories")
    public List<String> getCategories() {
        return grammarService.getAllGrammarCategories();
    }

    // Tải excel mẫu
    @GetMapping("/download-excel-template")
    public void downloadGrammarTemplate(HttpServletResponse response) throws IOException {
        grammarService.exportGrammarTemplate(response);
    }

    // Import dữ liệu từ file excel
    @PostMapping("/upload-excel")
    public ResponseEntity<?> uploadGrammarExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }
        try {
            List<Grammar> grammars = grammarService.importGrammarExcel(file);
            return ResponseEntity.ok("Imported " + grammars.size() + " grammar entries successfully!");
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to import file: " + e.getMessage());
        }
    }
}
