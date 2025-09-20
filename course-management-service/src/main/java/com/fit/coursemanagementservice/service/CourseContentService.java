package com.fit.coursemanagementservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.coursemanagementservice.constant.ContentType;
import com.fit.coursemanagementservice.constant.CourseStatus;
import com.fit.coursemanagementservice.dto.request.CourseContentRequest;
import com.fit.coursemanagementservice.entity.Course;
import com.fit.coursemanagementservice.entity.CourseContent;
import com.fit.coursemanagementservice.repository.CourseContentRepository;
import com.fit.coursemanagementservice.repository.CourseRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class CourseContentService {
    private final CourseRepository courseRepository;
    private final CourseContentRepository contentRepository;


    // Key: userId + courseId, Value: list of contentId đã trả
    private final Map<String, List<Long>> previewSessionMap = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Thêm CourseContent vào Course
    public CourseContent addCourseContent(UUID courseId, CourseContent content) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        content.setCourse(course);
        return contentRepository.save(content);
    }

    // Lấy danh sách Content
    public List<CourseContent> getAllContents(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        return contentRepository.findByCourseOrderByOrderIndexAsc(course);
    }

    // Lấy Content theo ID
    public CourseContent getContentById(Long contentId) {
        return contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("Content not found"));
    }

    // Cập nhật Content
    public CourseContent updateContent(Long contentId, CourseContentRequest request) throws JsonProcessingException {
        CourseContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("Content not found"));

        content.setContentType(request.getContentType());
        content.setContentDataJson(objectMapper.writeValueAsString(request.getContentDataJson()));
        content.setPreview(request.isPreview());
        content.setOrderIndex(request.getOrderIndex());

        return contentRepository.save(content);
    }

    // Xóa Content
    public void deleteContent(Long contentId) {
        CourseContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("Content not found"));
        contentRepository.delete(content);
    }

    // Lấy danh sách các preview content của một khóa học
    public List<CourseContent> getPreviewContents(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        return contentRepository.findByCourseAndIsPreviewTrueOrderByOrderIndexAsc(course);
    }

    // Tải excel mẫu
    public void generateTemplate(@PathVariable UUID courseId, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("CourseContents");

        // Dòng tiêu đề (Row 0)
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("OrderIndex");
        header.createCell(1).setCellValue("ContentType");
        header.createCell(2).setCellValue("IsPreview");
        header.createCell(3).setCellValue("Title");
        header.createCell(4).setCellValue("Question");
        header.createCell(5).setCellValue("Options");
        header.createCell(6).setCellValue("Answer");
        header.createCell(7).setCellValue("AudioUrl");
        header.createCell(8).setCellValue("ImageUrl");

        // Dòng hướng dẫn (Row 1)
        Row guide = sheet.createRow(1);
        guide.createCell(0).setCellValue("Thứ tự nội dung (1,2,3,...)");
        guide.createCell(1).setCellValue("Chỉ được chọn một trong các nội dung: SPEAKING/LISTENING/READING/WRITING/PRATICING");
        guide.createCell(2).setCellValue("Có cho xem trước không? Chỉ nhập true/false");
        guide.createCell(3).setCellValue("Tiêu đề bài học (ví dụ: Lesson 1: Greetings)");
        guide.createCell(4).setCellValue("Câu hỏi (ví dụ: What is your name?)");
        guide.createCell(5).setCellValue("Các lựa chọn (ví dụ: insist; that; attend; tomorrow) - Chỉ dành cho contentType = READING");
        guide.createCell(6).setCellValue("Đáp án (ví dụ: My name is Ton.)");
        guide.createCell(7).setCellValue("Link audio (nếu có)");
        guide.createCell(8).setCellValue("Link hình ảnh (nếu có)");

        // Style cho dòng hướng dẫn
        CellStyle guideStyle = workbook.createCellStyle();
        guideStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        guideStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Tô màu cảnh báo cho cột Options
        CellStyle warningStyle = workbook.createCellStyle();
        warningStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        warningStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        guide.getCell(5).setCellStyle(warningStyle);

        for (int i = 0; i <= 9; i++) {
            Cell cell = guide.getCell(i);
            if (cell == null) {
                cell = guide.createCell(i);
            }
            cell.setCellStyle(guideStyle);
        }

        // Đóng băng 2 dòng đầu
        sheet.createFreezePane(0, 2);

        // Tự động điều chỉnh kích thước cột
        for (int i = 0; i <= 9; i++) {
            sheet.autoSizeColumn(i);
        }

        // Thêm Data Validation cho ContentType
        DataValidationHelper validationHelper = sheet.getDataValidationHelper();
        CellRangeAddressList contentTypeRange = new CellRangeAddressList(2, 1000, 1, 1); // Cột B
        DataValidationConstraint contentTypeConstraint = validationHelper.createExplicitListConstraint(
                new String[]{"SPEAKING", "LISTENING", "READING", "WRITING", "PRATICING"}
        );
        DataValidation contentTypeValidation = validationHelper.createValidation(contentTypeConstraint, contentTypeRange);
        contentTypeValidation.setSuppressDropDownArrow(true);
        contentTypeValidation.setShowErrorBox(true);
        sheet.addValidationData(contentTypeValidation);

        // Ràng buộc cho cột Options: chỉ cho nhập nếu ContentType = READING
        // Công thức: =OR(B3="READING", F3="")
        for (int row = 2; row <= 1000; row++) {
            String formula = String.format("OR($B%d=\"READING\", ISBLANK($F%d))", row + 1, row + 1);
            CellRangeAddressList optionsRange = new CellRangeAddressList(row, row, 5, 5);
            DataValidationConstraint optionsConstraint = validationHelper.createCustomConstraint(formula);
            DataValidation optionsValidation = validationHelper.createValidation(optionsConstraint, optionsRange);
            optionsValidation.setShowErrorBox(true);
            optionsValidation.createErrorBox("Lỗi nhập liệu", "Chỉ được nhập Options nếu ContentType là READING.");
            sheet.addValidationData(optionsValidation);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=course_content_template.xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // Nhập file excel
    public List<CourseContent> importContents(UUID courseId, MultipartFile file) throws IOException {
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        if (courseOpt.isEmpty()) {
            throw new IllegalArgumentException("Course not found with id " + courseId);
        }
        Course course = courseOpt.get();

        List<CourseContent> contents = new ArrayList<>();

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        // Bỏ qua header + hướng dẫn
        for (int i = 2; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            // Bỏ qua dòng trống
            if (isRowEmpty(row)) continue;

            Integer orderIndex = (int) row.getCell(0).getNumericCellValue();
            String contentTypeStr = row.getCell(1).getStringCellValue();
            boolean isPreview = getBooleanCell(row, 2);
            String title = getStringCell(row, 3);
            String question = getStringCell(row, 4);
            String options = getStringCell(row, 5);
            String answer = getStringCell(row, 6);
            String audioUrl = getStringCell(row, 7);
            String imageUrl = getStringCell(row, 8);

            // Map vào contentDataJson
            String contentDataJson = String.format(
                    """
                    {
                        "title": "%s",
                        "question": "%s",
                        "options": "%s",
                        "answer": "%s",
                        "audioUrl": "%s",
                        "imageUrl": "%s"
                    }
                    """,
                    title, question, options, answer, audioUrl, imageUrl
            );

            CourseContent content = CourseContent.builder()
                    .course(course)
                    .contentType(ContentType.valueOf(contentTypeStr.toUpperCase()))
                    .isPreview(isPreview)
                    .orderIndex(orderIndex)
                    .contentDataJson(contentDataJson)
                    .build();

            contents.add(content);
        }

        workbook.close();

        return contentRepository.saveAll(contents);
    }
    private boolean isRowEmpty(Row row) {  // Hàm kiểm tra dòng có trống hay không
        for (int c = 0; c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }
    private String getStringCell(Row row, int index) { // Hàm lấy giá trị String từ ô, tránh lỗi null
        Cell cell = row.getCell(index);
        if (cell == null) return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }
    private boolean getBooleanCell(Row row, int index) { // Hàm lấy giá trị Boolean từ ô, tránh lỗi null
        Cell cell = row.getCell(index);
        if (cell == null) return false;

        if (cell.getCellType() == CellType.BOOLEAN) {
            return cell.getBooleanCellValue();
        } else if (cell.getCellType() == CellType.STRING) {
            return Boolean.parseBoolean(cell.getStringCellValue().trim());
        } else if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue() != 0;
        }

        return false;
    }


    // Dành cho học viên - Học viên lấy preview lesson tiếp theo theo index
    public CourseContent getNextPreviewContent(UUID userId, UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new IllegalStateException("Course is not published yet");
        }

        String key = userId.toString() + "_" + courseId.toString();
        List<Long> seen = previewSessionMap.getOrDefault(key, new ArrayList<>());

        List<CourseContent> remaining = contentRepository.findByCourseAndIsPreviewTrueOrderByOrderIndexAsc(course)
                .stream()
                .filter(c -> !seen.contains(c.getId()))
                .toList();

        if (remaining.isEmpty()) {
            previewSessionMap.remove(key); // reset session
            return null;
        }

        CourseContent nextContent = remaining.get(new Random().nextInt(remaining.size()));

        seen.add(nextContent.getId());
        previewSessionMap.put(key, seen);

        return nextContent;
    }
}
