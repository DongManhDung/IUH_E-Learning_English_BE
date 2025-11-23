package com.fit.listeningservice.controller.processingdata;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/listening-service/api/template")
@RequiredArgsConstructor
public class DownloadExcelTemplateController {

    @GetMapping("/listening-excel-template-download")
    public void downloadExcelTemplate(HttpServletResponse response) throws IOException {
        String filename = "listening_4part_template.xlsx";
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Listening Template");

            // HEADER ROW
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "partNumber", "testTitle", "conversationName", "questionText",
                    "questionAudioUrl", "imageUrl", "questionLevel", "choices",
                    "correctAnswer", "explanation", "transcript", "translation"
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

            // GUIDE ROW
            Row guideRow = sheet.createRow(1);
            String[] guide = {
                    "Dropdown: 1,2,3,4",
                    "Nhập testTitle đầy đủ, ví dụ: Part 1 Photos - Test 1",
                    "Chỉ nhập nếu part = 3 hoặc 4",
                    "Enter question text",
                    "Audio URL (mp3)",
                    "Image URL",
                    "BEGINNER/INTERMEDIATE/ADVANCED",
                    "Choices cách nhau bằng dấu ;",
                    "Correct answer",
                    "Explanation",
                    "Transcript",
                    "Translation"
            };

            CellStyle guideStyle = workbook.createCellStyle();
            guideStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            guideStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font guideFont = workbook.createFont();
            guideFont.setItalic(true);
            guideFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            guideStyle.setFont(guideFont);

            for (int i = 0; i < guide.length; i++) {
                Cell c = guideRow.createCell(i);
                c.setCellValue(guide[i]);
                c.setCellStyle(guideStyle);
            }

            // Dropdown for partNumber
            DataValidationHelper helper = sheet.getDataValidationHelper();
            DataValidationConstraint constraint =
                    helper.createExplicitListConstraint(new String[]{"1", "2", "3", "4"});

            CellRangeAddressList addressList = new CellRangeAddressList(2, 2000, 0, 0); // row 2 -> 2000
            DataValidation validation = helper.createValidation(constraint, addressList);
            validation.setShowErrorBox(true);

            sheet.addValidationData(validation);


            // Validation for conversationName based on partNumber
            String formula = "IF(OR($A3=1,$A3=2),LEN($C3)=0,IF(OR($A3=3,$A3=4),LEN($C3)>0,TRUE))";

            CellRangeAddressList conversationRange =
                    new CellRangeAddressList(2, 2000, 2, 2); // row 2 -> 2000, column C (index 2)

            DataValidationConstraint conversationConstraint =
                    helper.createCustomConstraint(formula);

            DataValidation conversationValidation =
                    helper.createValidation(conversationConstraint, conversationRange);

            conversationValidation.setShowErrorBox(true);
            conversationValidation.createErrorBox(
                    "Lỗi dữ liệu",
                    "Part 1 & 2: KHÔNG được nhập conversationName.\nPart 3 & 4: BẮT BUỘC nhập conversationName."
            );

            sheet.addValidationData(conversationValidation);

            // Sample Data Rows
            Object[][] sample = {
                    {1, "Part 1 Photos - Test 1", "", "What is the man doing?",
                            "https://example.com/q1.mp3", "", "BEGINNER",
                            "Fishing;Reading;Writing", "Fishing", "", "", ""},

                    {3, "Part 3 Conversation - Test 1", "Conversation 1",
                            "Where is she going?",
                            "https://example.com/q2.mp3", "", "BEGINNER",
                            "Office;Park", "Office", "", "", ""}
            };

            for (int i = 0; i < sample.length; i++) {
                Row r = sheet.createRow(i + 2);
                for (int j = 0; j < sample[i].length; j++) {
                    r.createCell(j).setCellValue(sample[i][j].toString());
                }
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(response.getOutputStream());
        }
    }
}
