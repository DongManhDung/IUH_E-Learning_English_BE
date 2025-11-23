package com.fit.writingservice.service;

import com.fit.writingservice.constant.Level;
import com.fit.writingservice.dto.WritingDTO;
import com.fit.writingservice.dto.WritingPrepareForAIDTO;
import com.fit.writingservice.entity.Writing;
import com.fit.writingservice.repository.WritingRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WritingService {
    private final WritingRepository writingRepository;

    // Hiển thị tất cả các bài viết
    public List<Writing> getAllWritings() {
        return writingRepository.findAll();
    }

    // Hiển thị tất cả các bài viết với phân trang
    public Page<Writing> getAllWritingsPageable(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return writingRepository.findAll(pageable);
    }

    // Tìm kiếm bài viết theo ID
    public Optional<Writing> getWritingById(Long id) {
        return writingRepository.findById(id);
    }

    // Tạo mới một bài viết dùng WritingDTO
    public Writing createWriting(WritingDTO writingDTO) {
        Writing writing = new Writing();
        writing.setTitle(writingDTO.getTitle());
        writing.setRequirement(writingDTO.getRequirement());
        writing.setLevel(writingDTO.getLevel());
        writing.setUrlImage(writingDTO.getUrlImage());
        return writingRepository.save(writing);
    }
    public Page<Writing> getByLevelPageable(Level level, int page, int size){
        Pageable pageable= PageRequest.of(page,size);
        return writingRepository.findByLevel(level,pageable);
    }

    // Cập nhật một bài viết dùng WritingDTO
    public Optional<Writing> updateWriting(Long id, WritingDTO writingDTO) {
        return writingRepository.findById(id).map(existingWriting -> {
            existingWriting.setTitle(writingDTO.getTitle());
            existingWriting.setRequirement(writingDTO.getRequirement());
            existingWriting.setLevel(writingDTO.getLevel());
            existingWriting.setUrlImage(writingDTO.getUrlImage());
            return writingRepository.save(existingWriting);
        });
    }

    // Xóa một bài viết theo ID
    public boolean deleteWriting(Long id) {
        if (writingRepository.existsById(id)) {
            writingRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Tải file excel mẫu
    public ByteArrayInputStream generateTemplate() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Writings");

        // Style cho header
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // Style cho hướng dẫn
        CellStyle guideStyle = workbook.createCellStyle();
        guideStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        guideStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Tạo header
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Title");
        headerRow.createCell(1).setCellValue("Requirement");
        headerRow.createCell(2).setCellValue("Level");
        headerRow.createCell(3).setCellValue("Url Image");

        for (int i = 0; i < 4; i++) {
            headerRow.getCell(i).setCellStyle(headerStyle);
        }

        // Hướng dẫn
        Row guideRow = sheet.createRow(1);
        guideRow.createCell(0).setCellValue("Nhập tiêu đề ngắn gọn cho đề writing (Tiếng Anh)");
        guideRow.createCell(1).setCellValue("Mô tả chi tiết yêu cầu viết (Tiếng Anh)");
        guideRow.createCell(2).setCellValue("Chọn Level từ dropdown");
        guideRow.createCell(3).setCellValue("URL ảnh minh họa (có thể để trống)");

        for (int i = 0; i < 4; i++) {
            guideRow.getCell(i).setCellStyle(guideStyle);
        }

        // Tạo dropdown cho cột Level (cột C, index 2)
        DataValidationHelper validationHelper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = validationHelper.createExplicitListConstraint(
                new String[]{"BEGINNER", "INTERMEDIATE", "ADVANCED"}
        );
        
        // Áp dụng dropdown từ dòng 2 đến dòng 1000 cho cột Level
        org.apache.poi.ss.util.CellRangeAddressList addressList = 
                new org.apache.poi.ss.util.CellRangeAddressList(2, 1000, 2, 2);
        DataValidation dataValidation = validationHelper.createValidation(constraint, addressList);
        dataValidation.setShowErrorBox(true);
        dataValidation.createErrorBox("Lỗi", "Vui lòng chọn một trong các giá trị: BEGINNER, INTERMEDIATE, ADVANCED");
        sheet.addValidationData(dataValidation);

        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }

        // Đóng băng 2 dòng đầu
        sheet.createFreezePane(0, 2);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return new ByteArrayInputStream(out.toByteArray());
    }

    // Import excel vào database
    public List<Writing> importFromExcel(MultipartFile file) throws IOException {
        List<Writing> writings = new ArrayList<>();

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        // Bỏ qua 2 dòng đầu (header và hướng dẫn)
        for (int i = 2; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String title = getCellValue(row.getCell(0));
            String requirement = getCellValue(row.getCell(1));
            String levelStr = getCellValue(row.getCell(2));
            String urlImage = getCellValue(row.getCell(3));

            // Validate cơ bản
            if (title == null || title.isBlank()) continue;
            if (requirement == null || requirement.isBlank()) continue;

            Level level;
            try {
                level = Level.valueOf(levelStr.trim().toUpperCase());
            } catch (Exception e) {
                continue; // skip nếu level không hợp lệ
            }

            Writing writing = new Writing();
            writing.setTitle(title);
            writing.setRequirement(requirement);
            writing.setLevel(level);
            writing.setUrlImage(urlImage);

            writings.add(writing);
        }

        workbook.close();
        return writingRepository.saveAll(writings);
    }
    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf(cell.getNumericCellValue());
        } else if (cell.getCellType() == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        }
        return null;
    }

    // Lấy các level enum
    public List<Writing> getByLevel(Level level) {
        return writingRepository.findByLevel(level);
    }

    // Tìm kiếm các bài viết theo từ khoá hoặc tiêu đề
    public List<Writing> searchWriting(String keyword) {
        return writingRepository.findByTitleContainingIgnoreCaseOrRequirementContainingIgnoreCase(keyword, keyword);
    }

    // Lấy ngẫu nhiên một bài viết theo level
    public Writing getRandomWritingByLevel(String displayName) {
        Level level = Level.fromDisplayName(displayName);
        if (level == null) {
            throw new IllegalArgumentException("Invalid level: " + displayName);
        }
        return writingRepository.findRandomByLevel(level.name());
    }

    // Gom dữ liệu bài Writing và nội dung người viết để gửi cho AI
    public WritingPrepareForAIDTO prepareWritingForAI(Writing writing, String userContent) {
        WritingPrepareForAIDTO writingForAI = new WritingPrepareForAIDTO();
        writingForAI.setTitle(writing.getTitle());
        writingForAI.setRequirement(writing.getRequirement());
        writingForAI.setLevel(writing.getLevel());
        writingForAI.setUrlImage(writing.getUrlImage());
        writingForAI.setUserContent(userContent);
        return writingForAI;
    }
}
