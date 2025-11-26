package com.fit.praticingservice.service.grammar;

import com.fit.praticingservice.constant.GrammarCategory;
import com.fit.praticingservice.dto.request.GrammarRequest;
import com.fit.praticingservice.entity.Grammar;
import com.fit.praticingservice.repository.GrammarRepository;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GrammarService {
    private final GrammarRepository grammarRepository;

    // Lấy tất cả ngữ pháp
    public List<Grammar> getAllGrammar() {
        return grammarRepository.findAll();
    }

    // Lấy tất cả ngữ pháp với phân trang
    public Page<Grammar> getAllGrammarWithPagination(int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return grammarRepository.findAll(pageable);
    }

    // Lấy ngữ pháp theo ID
    public Grammar getGrammarById(Long id) {
        return grammarRepository.findById(id).orElse(null);
    }

    // Tạo mới ngữ pháp
    public Grammar createGrammar(GrammarRequest grammarRequest) {
        Grammar grammar = new Grammar();
        grammar.setGrammarCategory(grammarRequest.getGrammarCategory());
        grammar.setTitleVietnamse(grammarRequest.getTitleVietnamse());
        grammar.setTitleEnglish(grammarRequest.getTitleEnglish());
        grammar.setDescription(grammarRequest.getDescription());
        grammar.setStructure(grammarRequest.getStructure());
        grammar.setExample(grammarRequest.getExample());
        grammar.setSignal(grammarRequest.getSignal());
        grammar.setUsage(grammarRequest.getUsage());
        grammar.setNote(grammarRequest.getNote());
        grammar.setCommonMistake(grammarRequest.getCommonMistake());
        return grammarRepository.save(grammar);
    }

    // Cập nhật ngữ pháp
    public Grammar updateGrammar(Long id, GrammarRequest grammarRequest) {
        Grammar existingGrammar = grammarRepository.findById(id).orElse(null);
        if (existingGrammar != null) {
            existingGrammar.setGrammarCategory(grammarRequest.getGrammarCategory());
            existingGrammar.setTitleVietnamse(grammarRequest.getTitleVietnamse());
            existingGrammar.setTitleEnglish(grammarRequest.getTitleEnglish());
            existingGrammar.setDescription(grammarRequest.getDescription());
            existingGrammar.setStructure(grammarRequest.getStructure());
            existingGrammar.setExample(grammarRequest.getExample());
            existingGrammar.setSignal(grammarRequest.getSignal());
            existingGrammar.setUsage(grammarRequest.getUsage());
            existingGrammar.setNote(grammarRequest.getNote());
            existingGrammar.setCommonMistake(grammarRequest.getCommonMistake());
            return grammarRepository.save(existingGrammar);
        }
        return null;
    }

    // Xóa ngữ pháp
    public boolean deleteGrammar(Long id) {
        if (grammarRepository.existsById(id)) {
            grammarRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Tìm kiếm ngữ pháp theo từ khóa trong tiêu đề
    public List<Grammar> searchGrammarByKeyword(String keyword) {
        return grammarRepository.searchByKeyword(keyword);
    }

    // Tìm kiếm ngữ pháp theo từ khóa với phân trang
    public Page<Grammar> searchGrammarByKeywordWithPagination(String keyword, int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        List<Grammar> searchResults = grammarRepository.searchByKeyword(keyword);
        
        // Áp dụng sorting
        searchResults = searchResults.stream()
            .sorted((g1, g2) -> {
                int comparison = 0;
                switch(sortBy) {
                    case "id":
                        comparison = g1.getId().compareTo(g2.getId());
                        break;
                    case "titleVietnamse":
                        comparison = g1.getTitleVietnamse().compareTo(g2.getTitleVietnamse());
                        break;
                    case "titleEnglish":
                        comparison = g1.getTitleEnglish().compareTo(g2.getTitleEnglish());
                        break;
                    default:
                        comparison = g1.getId().compareTo(g2.getId());
                }
                return sortDirection.equalsIgnoreCase("desc") ? -comparison : comparison;
            })
            .toList();
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), searchResults.size());
        
        List<Grammar> pageContent = searchResults.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, searchResults.size());
    }

    // Phân loại theo grammarCategory
    public List<Grammar> getGrammarByCategory(String category) {
        return grammarRepository.findAll().stream()
                .filter(grammar -> grammar.getGrammarCategory().getDisplayName().equalsIgnoreCase(category))
                .toList();
    }

    // Lọc ngữ pháp theo category với phân trang
    public Page<Grammar> getGrammarByCategoryWithPagination(String category, int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        List<Grammar> categoryResults = grammarRepository.findAll().stream()
                .filter(grammar -> grammar.getGrammarCategory().name().equalsIgnoreCase(category))
                .sorted((g1, g2) -> {
                    int comparison = 0;
                    switch(sortBy) {
                        case "id":
                            comparison = g1.getId().compareTo(g2.getId());
                            break;
                        case "titleVietnamse":
                            comparison = g1.getTitleVietnamse().compareTo(g2.getTitleVietnamse());
                            break;
                        case "titleEnglish":
                            comparison = g1.getTitleEnglish().compareTo(g2.getTitleEnglish());
                            break;
                        default:
                            comparison = g1.getId().compareTo(g2.getId());
                    }
                    return sortDirection.equalsIgnoreCase("desc") ? -comparison : comparison;
                })
                .toList();
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), categoryResults.size());
        
        List<Grammar> pageContent = categoryResults.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, categoryResults.size());
    }

    // Lấy các dữ liệu grammarCategory có trong enum GrammarCategory
    public List<String> getAllGrammarCategories() {
        return List.of(GrammarCategory.TENSE.getDisplayName(), GrammarCategory.STATEMENT.getDisplayName()).stream()
                .toList();
    }

    // Tải excel file template
    public void exportGrammarTemplate(HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Grammar Template");

        String[] headers = {"Grammar Category", "Title Vietnamese", "Title English",
                "Description", "Structure", "Example", "Signal", "Usage",
                "Note", "Common Mistake"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);

            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            cell.setCellStyle(style);
        }

        // Hướng dẫn chi tiết
        Row guideRow = sheet.createRow(1);
        guideRow.createCell(0).setCellValue("Loại ngữ pháp: Chọn STATEMENT hoặc TENSE");
        guideRow.createCell(1).setCellValue("Tiêu đề ngữ pháp bằng tiếng Việt");
        guideRow.createCell(2).setCellValue("Tiêu đề ngữ pháp bằng tiếng Anh");
        guideRow.createCell(3).setCellValue("Mô tả chi tiết ngữ pháp");
        guideRow.createCell(4).setCellValue("Cấu trúc ngữ pháp");
        guideRow.createCell(5).setCellValue("Ví dụ minh họa");
        guideRow.createCell(6).setCellValue("Các từ khóa nhận biết ngữ pháp (signal words)");
        guideRow.createCell(7).setCellValue("Cách sử dụng ngữ pháp");
        guideRow.createCell(8).setCellValue("Ghi chú bổ sung");
        guideRow.createCell(9).setCellValue("Các lỗi thường gặp");

        // Highlight dòng hướng dẫn
        CellStyle guideStyle = workbook.createCellStyle();
        guideStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        guideStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        for (int i = 0; i < headers.length; i++) {
            guideRow.getCell(i).setCellStyle(guideStyle);
        }

        sheet.createFreezePane(0, 2);

        // Ví dụ
        Row exampleRow = sheet.createRow(2);
        exampleRow.createCell(0).setCellValue("TENSE");
        exampleRow.createCell(1).setCellValue("Thì hiện tại đơn");
        exampleRow.createCell(2).setCellValue("Present Simple");
        exampleRow.createCell(3).setCellValue("Diễn tả thói quen, sự thật hiển nhiên");
        exampleRow.createCell(4).setCellValue("S + V(s/es) + O");
        exampleRow.createCell(5).setCellValue("I go to school every day.");
        exampleRow.createCell(6).setCellValue("every day, usually, often");
        exampleRow.createCell(7).setCellValue("Dùng cho hành động thường xuyên, sự thật");
        exampleRow.createCell(8).setCellValue("Chú ý thêm 's' với ngôi thứ 3 số ít");
        exampleRow.createCell(9).setCellValue("Sai khi bỏ 's' với he/she/it");

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Tạo dropdown cho cột Grammar Category
        DataValidationHelper validationHelper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = validationHelper.createExplicitListConstraint(
                new String[]{"STATEMENT", "TENSE"}
        );
        
        // Áp dụng dropdown cho toàn bộ cột A (từ hàng 2 trở đi - sau example row)
        org.apache.poi.ss.util.CellRangeAddressList addressList = 
                new org.apache.poi.ss.util.CellRangeAddressList(2, 1000, 0, 0);
        DataValidation dataValidation = validationHelper.createValidation(constraint, addressList);
        dataValidation.setShowErrorBox(true);
        dataValidation.setErrorStyle(DataValidation.ErrorStyle.STOP);
        dataValidation.createErrorBox("Invalid Input", "Please select STATEMENT or TENSE from the dropdown list.");
        sheet.addValidationData(dataValidation);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=grammar_template.xlsx");
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
    }

    // Import dữ liệu từ file excel
    public List<Grammar> importGrammarExcel(MultipartFile file) throws IOException {
        List<Grammar> grammars = new ArrayList<>();
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        // Bỏ header và dòng hướng dẫn (2 dòng đầu)
        for (int i = 2; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Grammar grammar = new Grammar();
            // Đọc từng cột
            grammar.setGrammarCategory(parseCategory(getCellValue(row.getCell(0))));
            grammar.setTitleVietnamse(getCellValue(row.getCell(1)));
            grammar.setTitleEnglish(getCellValue(row.getCell(2)));
            grammar.setDescription(getCellValue(row.getCell(3)));
            grammar.setStructure(getCellValue(row.getCell(4)));
            grammar.setExample(getCellValue(row.getCell(5)));
            grammar.setSignal(getCellValue(row.getCell(6)));
            grammar.setUsage(getCellValue(row.getCell(7)));
            grammar.setNote(getCellValue(row.getCell(8)));
            grammar.setCommonMistake(getCellValue(row.getCell(9)));

            grammars.add(grammar);
        }

        // Lưu vào database
        grammarRepository.saveAll(grammars);
        workbook.close();
        return grammars;
    }
    private GrammarCategory parseCategory(String value) {
        if (value == null) return null;
        try {
            return GrammarCategory.valueOf(value.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue();
        else if (cell.getCellType() == CellType.NUMERIC) return String.valueOf(cell.getNumericCellValue());
        else if (cell.getCellType() == CellType.BOOLEAN) return String.valueOf(cell.getBooleanCellValue());
        else return null;
    }
}
