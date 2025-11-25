package com.fit.speakingservice.service;

import com.fit.speakingservice.constant.Level;
import com.fit.speakingservice.constant.QuestionType;
import com.fit.speakingservice.entity.ToeicSpeaking;
import com.fit.speakingservice.repository.ToeicSpeakingRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExcelService {
    private final ToeicSpeakingRepository toeicSpeakingRepository;

    // Tạo file Excel mẫu để người dùng tải về
    public byte[] generateExcelTemplate() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            // Tạo sheet chính cho dữ liệu
            XSSFSheet dataSheet = workbook.createSheet("TOEIC Speaking Data");
            
            // Tạo sheet ẩn cho các giá trị enum
            XSSFSheet hiddenSheet = workbook.createSheet("Hidden Data");
            workbook.setSheetHidden(1, true);

            // Tạo các style
            XSSFCellStyle headerStyle = createHeaderStyle(workbook);
            XSSFCellStyle instructionStyle = createInstructionStyle(workbook);
            XSSFCellStyle dataStyle = createDataStyle(workbook);
            XSSFCellStyle requiredStyle = createRequiredStyle(workbook);

            // Tạo sheet hướng dẫn
            createInstructionSheet(workbook);

            // Thiết lập dữ liệu cho dropdown trong hidden sheet
            setupHiddenSheetData(hiddenSheet);

            // Tạo header cho data sheet
            createDataSheetHeader(dataSheet, headerStyle, requiredStyle);

            // Tạo hàng hướng dẫn ngay dưới header
            createGuidanceRow(dataSheet, instructionStyle);

            // Tạo 3 hàng dữ liệu mẫu
            createSampleDataRows(dataSheet, dataStyle);

            // Thêm validation cho các cột
            addDataValidation(dataSheet, workbook);

            // Tự động điều chỉnh độ rộng cột
            for (int i = 0; i < 6; i++) {
                dataSheet.autoSizeColumn(i);
                dataSheet.setColumnWidth(i, dataSheet.getColumnWidth(i) + 2000);
            }

            // Đặt độ rộng cụ thể cho một số cột
            dataSheet.setColumnWidth(1, 15000); // Question Content
            dataSheet.setColumnWidth(2, 10000); // Image URL

            // Freeze pane (đóng băng) 2 hàng đầu
            dataSheet.createFreezePane(0, 2);

            // Xuất ra byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    // Nhập dữ liệu từ file Excel
    public List<ToeicSpeaking> importFromExcel(MultipartFile file) throws IOException {
        List<ToeicSpeaking> toeicSpeakingList = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheet("TOEIC Speaking Data");
            
            if (sheet == null) {
                throw new RuntimeException("Không tìm thấy sheet 'TOEIC Speaking Data' trong file Excel");
            }

            // Bắt đầu từ hàng thứ 3 (index 2) vì hàng 0 là header, hàng 1 là guidance
            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                
                if (row == null || isRowEmpty(row)) {
                    continue;
                }

                try {
                    ToeicSpeaking speaking = parseRowToToeicSpeaking(row, i + 1);
                    toeicSpeakingList.add(speaking);
                } catch (Exception e) {
                    errors.add("Lỗi tại hàng " + (i + 1) + ": " + e.getMessage());
                }
            }
        }

        if (!errors.isEmpty()) {
            throw new RuntimeException("Có lỗi khi import dữ liệu:\n" + String.join("\n", errors));
        }

        if (toeicSpeakingList.isEmpty()) {
            throw new RuntimeException("Không có dữ liệu hợp lệ để import");
        }

        // Lưu tất cả vào database
        return toeicSpeakingRepository.saveAll(toeicSpeakingList);
    }

    // Các private helper methods
    private void createInstructionSheet(XSSFWorkbook workbook) {
        XSSFSheet sheet = workbook.createSheet("Hướng dẫn");
        workbook.setSheetOrder("Hướng dẫn", 0);

        // Điều chỉnh độ rộng cột
        sheet.setColumnWidth(0, 20000);
    }

    private void setupHiddenSheetData(XSSFSheet hiddenSheet) {
        // Tạo danh sách QuestionType
        List<String> questionTypes = Arrays.stream(QuestionType.values())
                .map(Enum::name)
                .collect(Collectors.toList());
        
        for (int i = 0; i < questionTypes.size(); i++) {
            Row row = hiddenSheet.createRow(i);
            Cell cell = row.createCell(0);
            cell.setCellValue(questionTypes.get(i));
        }

        // Tạo danh sách Level
        List<String> levels = Arrays.stream(Level.values())
                .map(Enum::name)
                .collect(Collectors.toList());
        
        for (int i = 0; i < levels.size(); i++) {
            Row row = hiddenSheet.getRow(i);
            if (row == null) {
                row = hiddenSheet.createRow(i);
            }
            Cell cell = row.createCell(1);
            cell.setCellValue(levels.get(i));
        }
    }

    private void createDataSheetHeader(XSSFSheet dataSheet, XSSFCellStyle headerStyle, XSSFCellStyle requiredStyle) {
        Row headerRow = dataSheet.createRow(0);
        
        String[] headers = {
            "Question Type (*)", 
            "Question Content (*)", 
            "Image URL", 
            "Question Level (*)", 
            "Response Time (*)"
        };
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            
            // Các cột bắt buộc dùng style đỏ
            if (headers[i].contains("(*)")) {
                cell.setCellStyle(requiredStyle);
            } else {
                cell.setCellStyle(headerStyle);
            }
        }
    }

    private void createGuidanceRow(XSSFSheet dataSheet, XSSFCellStyle instructionStyle) {
        Row guidanceRow = dataSheet.createRow(1);
        
        String[] guidances = {
            "Chọn từ dropdown",
            "Nhập nội dung câu hỏi",
            "URL hình ảnh (nếu có)",
            "Chọn độ khó",
            "VD: 45 seconds"
        };
        
        for (int i = 0; i < guidances.length; i++) {
            Cell cell = guidanceRow.createCell(i);
            cell.setCellValue(guidances[i]);
            cell.setCellStyle(instructionStyle);
        }
    }

    private void createSampleDataRows(XSSFSheet dataSheet, XSSFCellStyle dataStyle) {
        // Mẫu 1: READ_TEXT_ALOUD
        Row sample1 = dataSheet.createRow(2);
        createCell(sample1, 0, "READ_TEXT_ALOUD", dataStyle);
        createCell(sample1, 1, "Read the following text aloud: 'Technology has revolutionized the way we communicate.'", dataStyle);
        createCell(sample1, 2, "", dataStyle);
        createCell(sample1, 3, "BEGINNER", dataStyle);
        createCell(sample1, 4, "45 seconds", dataStyle);

        // Mẫu 2: DESCRIBE_PICTURE
        Row sample2 = dataSheet.createRow(3);
        createCell(sample2, 0, "DESCRIBE_PICTURE", dataStyle);
        createCell(sample2, 1, "Describe the picture in detail. What do you see?", dataStyle);
        createCell(sample2, 2, "https://example.com/image.jpg", dataStyle);
        createCell(sample2, 3, "INTERMEDIATE", dataStyle);
        createCell(sample2, 4, "60 seconds", dataStyle);

        // Mẫu 3: EXPRESS_OPINION
        Row sample3 = dataSheet.createRow(4);
        createCell(sample3, 0, "EXPRESS_OPINION", dataStyle);
        createCell(sample3, 1, "Do you agree that social media has more advantages than disadvantages? Explain your opinion.", dataStyle);
        createCell(sample3, 2, "", dataStyle);
        createCell(sample3, 3, "ADVANCED", dataStyle);
        createCell(sample3, 4, "90 seconds", dataStyle);
    }

    private void createCell(Row row, int column, String value, XSSFCellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void addDataValidation(XSSFSheet dataSheet, XSSFWorkbook workbook) {
        DataValidationHelper validationHelper = dataSheet.getDataValidationHelper();
        XSSFSheet hiddenSheet = workbook.getSheet("Hidden Data");

        // Validation cho Question Type (cột A, từ hàng 3 trở đi)
        int questionTypeCount = (int) Arrays.stream(QuestionType.values()).count();
        String questionTypeFormula = "'" + hiddenSheet.getSheetName() + "'!$A$1:$A$" + questionTypeCount;
        CellRangeAddressList questionTypeRange = new CellRangeAddressList(2, 1000, 0, 0);
        DataValidationConstraint questionTypeConstraint = validationHelper.createFormulaListConstraint(questionTypeFormula);
        DataValidation questionTypeValidation = validationHelper.createValidation(questionTypeConstraint, questionTypeRange);
        questionTypeValidation.setShowErrorBox(true);
        questionTypeValidation.createErrorBox("Lỗi", "Vui lòng chọn giá trị từ danh sách dropdown");
        questionTypeValidation.setSuppressDropDownArrow(true);
        dataSheet.addValidationData(questionTypeValidation);

        // Validation cho Question Level (cột D, từ hàng 3 trở đi)
        int levelCount = (int) Arrays.stream(Level.values()).count();
        String levelFormula = "'" + hiddenSheet.getSheetName() + "'!$B$1:$B$" + levelCount;
        CellRangeAddressList levelRange = new CellRangeAddressList(2, 1000, 3, 3);
        DataValidationConstraint levelConstraint = validationHelper.createFormulaListConstraint(levelFormula);
        DataValidation levelValidation = validationHelper.createValidation(levelConstraint, levelRange);
        levelValidation.setShowErrorBox(true);
        levelValidation.createErrorBox("Lỗi", "Vui lòng chọn giá trị từ danh sách dropdown");
        levelValidation.setSuppressDropDownArrow(true);
        dataSheet.addValidationData(levelValidation);
    }

    private ToeicSpeaking parseRowToToeicSpeaking(Row row, int rowNumber) {
        ToeicSpeaking speaking = new ToeicSpeaking();

        // Question Type (cột 0) - BẮT BUỘC
        String questionTypeStr = getCellValueAsString(row.getCell(0));
        if (questionTypeStr == null || questionTypeStr.trim().isEmpty()) {
            throw new RuntimeException("Question Type không được để trống");
        }
        try {
            speaking.setQuestionType(QuestionType.valueOf(questionTypeStr.trim()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Question Type không hợp lệ: " + questionTypeStr);
        }

        // Question Content (cột 1) - BẮT BUỘC
        String questionContent = getCellValueAsString(row.getCell(1));
        if (questionContent == null || questionContent.trim().isEmpty()) {
            throw new RuntimeException("Question Content không được để trống");
        }
        speaking.setQuestionContent(questionContent.trim());

        // Image URL (cột 2) - TÙY CHỌN
        String imageUrl = getCellValueAsString(row.getCell(2));
        speaking.setImageUrl(imageUrl != null && !imageUrl.trim().isEmpty() ? imageUrl.trim() : null);

        // Question Level (cột 3) - BẮT BUỘC
        String levelStr = getCellValueAsString(row.getCell(3));
        if (levelStr == null || levelStr.trim().isEmpty()) {
            throw new RuntimeException("Question Level không được để trống");
        }
        try {
            speaking.setQuestionLevel(Level.valueOf(levelStr.trim()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Question Level không hợp lệ: " + levelStr);
        }

        // Response Time (cột 4) - BẮT BUỘC
        String responseTime = getCellValueAsString(row.getCell(4));
        if (responseTime == null || responseTime.trim().isEmpty()) {
            throw new RuntimeException("Response Time không được để trống");
        }
        speaking.setResponseTime(responseTime.trim());

        return speaking;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return null;
            default:
                return null;
        }
    }

    private boolean isRowEmpty(Row row) {
        if (row == null) {
            return true;
        }
        
        for (int i = 0; i <= 4; i++) { // Kiểm tra tất cả các cột
            Cell cell = row.getCell(i);
            String value = getCellValueAsString(cell);
            if (value != null && !value.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // ==================== STYLE METHODS ====================

    private XSSFCellStyle createHeaderStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }

    private XSSFCellStyle createRequiredStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.RED.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }

    private XSSFCellStyle createInstructionStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setItalic(true);
        font.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }

    private XSSFCellStyle createDataStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.TOP);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }
}
