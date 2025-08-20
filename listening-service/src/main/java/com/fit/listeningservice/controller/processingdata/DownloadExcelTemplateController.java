package com.fit.listeningservice.controller.processingdata;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/listening-service/api/template")
@RequiredArgsConstructor
public class DownloadExcelTemplateController {

//    Tải file Excel mẫu
    @GetMapping("/listening-excel-template-download")
    public void downloadExcelTemplate(HttpServletResponse response) throws IOException {
        String filename = "listening_4part_template.xlsx";
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Listening Template");

            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "partNumber", "testNumber", "conversationNumber", "questionText",
                    "questionAudioUrl", "imageUrl", "questionLevel", "choices",
                    "correctAnswer", "explanation", "transcript", "translation"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle headerStyle = workbook.createCellStyle();
                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerStyle.setFont(headerFont);
                cell.setCellStyle(headerStyle);
            }

            // Tạo dòng hướng dẫn + highlight
            Row guideRow = sheet.createRow(1);
            String[] guide = {
                    "1=Part 1 Photos, 2=Part 2 Question Response, 3=Part 3 Conversation, 4=Part 4 Short Talks",
                    "Test number e.g., 1,2...",
                    "Conversation number e.g., 1,2...",
                    "Enter question text",
                    "Link to question audio (mp3)",
                    "Link to image (optional)",
                    "BEGINNER/INTERMEDIATE/ADVANCED",
                    "Separate choices by semicolon ; e.g., Choice1;Choice2;Choice3",
                    "Correct answer matching one of the choices",
                    "Explanation text",
                    "Transcript text",
                    "Translation text"
            };

            CellStyle guideStyle = workbook.createCellStyle();
            guideStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            guideStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font guideFont = workbook.createFont();
            guideFont.setItalic(true);
            guideFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            guideStyle.setFont(guideFont);

            for (int i = 0; i < guide.length; i++) {
                Cell cell = guideRow.createCell(i);
                cell.setCellValue(guide[i]);
                cell.setCellStyle(guideStyle);
            }

            sheet.createFreezePane(0, 2);

            Object[][] exampleData = {
                    {1, 1, 1, "What is the man doing?", "https://example.com/q1.mp3", "https://example.com/img1.png",
                            "BEGINNER", "Fishing;Reading;Writing;Running", "Fishing", "The man is fishing.", "The man is fishing.", "Người đàn ông đang câu cá."},
                    {2, 1, 1, "Where is the woman going?", "https://example.com/q2.mp3", "https://example.com/img2.png",
                            "BEGINNER", "Office;Park;Market", "Office", "", "The woman is going to the office.", "Người phụ nữ đang đi đến văn phòng."},
            };

            for (int i = 0; i < exampleData.length; i++) {
                Row row = sheet.createRow(i + 2); // Hàng thứ 3 trở đi
                for (int j = 0; j < exampleData[i].length; j++) {
                    row.createCell(j).setCellValue(exampleData[i][j].toString());
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(response.getOutputStream());
        }
    }
}
