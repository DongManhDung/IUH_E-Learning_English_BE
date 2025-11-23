package com.fit.readingservice.controller.processingdata;

import com.fit.readingservice.entity.ReadingContainer;
import com.fit.readingservice.service.dataProcessing.DataProcessingService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFDataValidationHelper;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/reading-service/api/template")
@RequiredArgsConstructor
public class DataProcessingController {

    private final DataProcessingService dataProcessingService;

//  Dành cho giảng viên
//  Tải excel mẫu
    @GetMapping("/reading-excel-template-download")
    public void downloadExcelTemplate(HttpServletResponse response) throws IOException {
        String filename = "reading_3part_template.xlsx";
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        try (Workbook workbook = new XSSFWorkbook()){
            XSSFSheet sheet = (XSSFSheet) workbook.createSheet("Reading Template");
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "passage_number (Part 7)","passageTitle (Part 7)",
                    "passageText (Part 7)", "sectionTitle", "questionType", "questionLevel", "questionText",
                    "options", "correctAnswer", "explanation"
            };

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Create constraint/instruction row
            Row constraintRow = sheet.createRow(1);
            String[] constraints = {
                    "Only for READING_COMPREHENSION (Part 7)",
                    "Only for READING_COMPREHENSION (Part 7)",
                    "Only for READING_COMPREHENSION (Part 7)",
                    "Required: Select from dropdown",
                    "Fixed: MULTIPLE_CHOICE (Do not change)",
                    "Required: Select from dropdown",
                    "Required: Enter question text",
                    "Required: Separate options with semicolon (;)",
                    "Required: Must match one option exactly",
                    "Optional: Provide explanation"
            };

            CellStyle constraintStyle = workbook.createCellStyle();
            Font constraintFont = workbook.createFont();
            constraintFont.setItalic(true);
            constraintFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            constraintStyle.setFont(constraintFont);
            constraintStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            constraintStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            constraintStyle.setWrapText(true);

            for (int i = 0; i < constraints.length; i++) {
                Cell cell = constraintRow.createCell(i);
                cell.setCellValue(constraints[i]);
                cell.setCellStyle(constraintStyle);
            }

            // Set row height for better visibility
            constraintRow.setHeightInPoints(30);

            // Freeze first 2 rows (header + constraint)
            sheet.createFreezePane(0, 2);

            // Add data validation for sectionTitle column (column index 3)
            XSSFDataValidationHelper validationHelper = new XSSFDataValidationHelper(sheet);
            
            // SectionTitle dropdown (column 3, starting from row 2)
            CellRangeAddressList sectionTitleRange = new CellRangeAddressList(2, 1000, 3, 3);
            DataValidationConstraint sectionTitleConstraint = validationHelper.createExplicitListConstraint(
                    new String[]{"INCOMPLETE_SENTENCES", "TEXT_COMPLETION", "READING_COMPREHENSION"}
            );
            DataValidation sectionTitleValidation = validationHelper.createValidation(sectionTitleConstraint, sectionTitleRange);
            sectionTitleValidation.setShowErrorBox(true);
            sectionTitleValidation.createErrorBox("Invalid Input", "Please select a valid section title from the dropdown.");
            sheet.addValidationData(sectionTitleValidation);

            // QuestionLevel dropdown (column 5, starting from row 2)
            CellRangeAddressList questionLevelRange = new CellRangeAddressList(2, 1000, 5, 5);
            DataValidationConstraint questionLevelConstraint = validationHelper.createExplicitListConstraint(
                    new String[]{"BEGINNER", "INTERMEDIATE", "ADVANCED"}
            );
            DataValidation questionLevelValidation = validationHelper.createValidation(questionLevelConstraint, questionLevelRange);
            questionLevelValidation.setShowErrorBox(true);
            questionLevelValidation.createErrorBox("Invalid Input", "Please select a valid question level from the dropdown.");
            sheet.addValidationData(questionLevelValidation);

            Object[][] exampleData = {
                    //Part 5
                    {"","", "",
                            "INCOMPLETE_SENTENCES", "MULTIPLE_CHOICE", "BEGINNER", "She _______ to the store every Saturday.",
                            "go;goes;going;gone", "goes", "The singular subject 'She' requires the third-person singular verb 'goes' in the present tense."
                    },
                    // Part 6
                    {
                            "", "", "The annual company picnic will be held on August 20, 2025, at Central Park. All employees and their families are invited to join us for a day of fun activities, games, and a barbecue lunch. Please RSVP by August 1 to ensure we have enough food and supplies for everyone.",
                            "TEXT_COMPLETION", "MULTIPLE_CHOICE", "INTERMEDIATE", "What is the deadline to RSVP for the company picnic?",
                            "August 1;August 10;August 15;August 20", "August 1",
                            "The passage states that employees should RSVP by August 1 to ensure enough food and supplies."
                    },
                    // Part 7 Question 1
                    {
                        "1", "Office Maintenance Schedule Announcement", "Dear Employees,\\nDue to scheduled maintenance, our office at 789 Elm Road will be closed from July 14 to July 15, 2025. All critical tasks must be finalized by July 11, and sensitive documents should be stored in the secure vault. Remote work is authorized during the closure. The office reopens on July 16. For urgent concerns, contact the facilities team at facilities@company.com or call 555-0123.\\n\\nSincerely,\\nFacilities Department",
                            "READING_COMPREHENSION","MULTIPLE_CHOICE", "BEGINNER", "What is the reason for the office closure?",
                            "Staff training session;Scheduled maintenance;Public holiday;Office relocation", "Scheduled maintenance",
                            "The passage specifies that the office will be closed due to scheduled maintenance."
                    },
                    // Part 7 Question 2
                    {
                        "2", "Office Maintenance Schedule Announcement", "Dear Employees,\\nDue to scheduled maintenance, our office at 789 Elm Road will be closed from July 14 to July 15, 2025. All critical tasks must be finalized by July 11, and sensitive documents should be stored in the secure vault. Remote work is authorized during the closure. The office reopens on July 16. For urgent concerns, contact the facilities team at facilities@company.com or call 555-0123.\\n\\nSincerely,\\nFacilities Department",
                            "READING_COMPREHENSION", "MULTIPLE_CHOICE", "INTERMEDIATE", "By when must critical tasks be completed?",
                            "July 10, 2025;July 11, 2025;July 14, 2025;July 15, 2025", "July 11, 2025",
                            "The passage states that all critical tasks must be finalized by July 11."
                    },
                    // Part 7 Question 3
                    {
                        "3", "Office Maintenance Schedule Announcement", "Dear Employees,\\nDue to scheduled maintenance, our office at 789 Elm Road will be closed from July 14 to July 15, 2025. All critical tasks must be finalized by July 11, and sensitive documents should be stored in the secure vault. Remote work is authorized during the closure. The office reopens on July 16. For urgent concerns, contact the facilities team at facilities@company.com or call 555-0123.\\n\\nSincerely,\\nFacilities Department",
                            "READING_COMPREHENSION", "MULTIPLE_CHOICE", "ADVANCED", "Where should sensitive documents be stored?",
                            "In desk drawers;In the secure vault;On shared drives;With the facilities team", "In the secure vault",
                            "The passage instructs employees to store sensitive documents in the secure vault."
                    }
            };

            for (int i = 0; i < exampleData.length; i++) {
                Row row = sheet.createRow(i + 2); // Start from row 2 (after header and constraint rows)
                for (int j = 0; j < exampleData[i].length; j++) {
                    row.createCell(j).setCellValue(exampleData[i][j].toString());
                }
            }

            // Auto-size columns for better readability
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                // Ensure minimum width for better visibility
                if (sheet.getColumnWidth(i) < 3000) {
                    sheet.setColumnWidth(i, 3000);
                }
            }

            // Ghi workbook ra response
            workbook.write(response.getOutputStream());
        }
    }

//  Upload excel lên lại
    @PostMapping("/upload-excel")
    public String uploadExcel(@RequestParam("file") MultipartFile file) throws Exception {
        dataProcessingService.uploadReadingExcel(file);
        return "Upload Excel thành công!";
    }
//  Upload tay (Thủ công)
    @PostMapping(value = "/upload-manual", consumes = "application/json")
    public ReadingContainer uploadManual(@RequestBody ReadingContainer container) throws Exception {
        return dataProcessingService.saveManualReading(container);
    }
//  Sửa dữ liệu
    @PutMapping(value = "/reading-container/{id}", consumes = "application/json")
    public ReadingContainer updateContainer(@PathVariable("id") Long containerId,
                                            @RequestBody ReadingContainer updatedContainer) throws Exception {
        return dataProcessingService.updateReadingContainer(containerId, updatedContainer);
    }
//  Các thao tác xóa dữ liệu
    @DeleteMapping("/question/{id}")
    public String deleteQuestion(@PathVariable("id") Long questionId) throws Exception {
        dataProcessingService.deleteQuestion(questionId);
        return "Question deleted successfully!";
    }

    @DeleteMapping("/item/{id}")
    public String deleteItem(@PathVariable("id") Long itemId) throws Exception {
        dataProcessingService.deleteItem(itemId);
        return "Item (passage) deleted successfully!";
    }

    @DeleteMapping("/section/{id}")
    public String deleteSection(@PathVariable("id") Long sectionId) throws Exception {
        dataProcessingService.deleteSection(sectionId);
        return "Section deleted successfully!";
    }

    @DeleteMapping("/container/{id}")
    public String deleteContainer(@PathVariable("id") Long containerId) throws Exception {
        dataProcessingService.deleteContainer(containerId);
        return "ReadingContainer deleted successfully!";
    }
}
