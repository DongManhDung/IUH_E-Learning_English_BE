package com.fit.listeningservice.controller.processingdata;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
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
                "partName", "testTitle", "conversationName", "conversationAudioUrl",
                "questionText", "questionAudioUrl", "imageUrl", "questionLevel",
                "choices", "correctAnswer", "explanation", "transcript", "translation"
        };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // Tạo dữ liệu mẫu
        Object[][] exampleData = {
                {"part-1-photos", "test_1", "conversation_1", "https://example.com/audio1.mp3",
                        "What is the man doing?", "https://example.com/q1.mp3", "https://example.com/img1.png",
                        "BEGINNER", "A;B;C;D", "A", "The man is fishing.", "The man is fishing.", "Người đàn ông đang câu cá."},
                {"part-2-question-response", "test_1", "conversation_1", "https://example.com/audio2.mp3",
                        "Where is the woman going?", "https://example.com/q2.mp3", "https://example.com/img2.png",
                        "BEGINNER", "A;B;C", "B", "", "The woman is going to the office.", "Người phụ nữ đang đi đến văn phòng."},
                {"part-3-conversation", "test_1", "conversation_1", "https://example.com/audio3.mp3",
                        "What are they discussing?", "https://example.com/q3.mp3", "https://example.com/img3.png",
                        "INTERMEDIATE", "A training seminar;The installation of a television;The date of a presentation;A software upgrade", "The installation of a television", "", "Hello, I'm Stephen from Home Appliance Mard...", "Xin chào, tôi là Stephen từ gia đình thiết bị Mard..."},
                {"part-4-short-talks", "test_1", "conversation_1", "https://example.com/audio4.mp3",
                        "What are the listeners training to be?", "https://example.com/q4.mp3", "https://example.com/img4.png",
                        "INTERMEDIATE", "Factory workers;Store owners;Restaurants chefs;Medical workers", "Restaurants chefs", "", "Hello everyone. Welcome to your first day at Valencia's Culinary Training Center...", "Xin chào tất cả mọi người. Chào mừng bạn đến ngày đầu tiên của bạn tại Trung tâm đào tạo ẩm thực của Valencia..."}
        };

        for (int i = 0; i < exampleData.length; i++) {
            Row row = sheet.createRow(i + 1);
            for (int j = 0; j < exampleData[i].length; j++) {
                row.createCell(j).setCellValue(exampleData[i][j].toString());
            }
        }

        // Auto-size các cột cho đẹp
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Ghi workbook ra response
        workbook.write(response.getOutputStream());
    }
}
}
