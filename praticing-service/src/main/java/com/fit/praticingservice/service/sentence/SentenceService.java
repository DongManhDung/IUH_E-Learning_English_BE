package com.fit.praticingservice.service.sentence;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.dto.request.SentenceRequest;
import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.repository.SentenceRepository;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SentenceService {
    private final SentenceRepository sentenceRepository;

    // Lấy tất cả các câu
    public List<Sentence> getAllSentences() {
        return sentenceRepository.findAll();
    }

    // Lấy câu theo ID
    public Sentence getSentenceById(Long id) {
        return sentenceRepository.findById(id).orElseThrow(() -> new RuntimeException("Sentence not found"));
    }

    // Update câu
    public Sentence updateSentence(Long id, SentenceRequest sentenceRequest) {
        Sentence existingSentence = getSentenceById(id);
        existingSentence.setEnglishSentence(sentenceRequest.getEnglishSentence());
        existingSentence.setVietnameseTranslation(sentenceRequest.getVietnameseTranslation());
        existingSentence.setLevel(sentenceRequest.getLevel());
        return sentenceRepository.save(existingSentence);
    }

    // Xóa câu
    public void deleteSentence(Long id) {
        sentenceRepository.deleteById(id);
    }
    // Lấy các giá trị enum level
    public List<String> getAllLevels() {
        return List.of(Level.BEGINNER.getLevel(), Level.INTERMEDIATE.getLevel(), Level.ADVANCED.getLevel());
    }

    // Thêm câu mới
    public Sentence addSentence(SentenceRequest sentenceRequest) {
        Sentence newSentence = new Sentence();
        newSentence.setEnglishSentence(sentenceRequest.getEnglishSentence());
        newSentence.setVietnameseTranslation(sentenceRequest.getVietnameseTranslation());
        newSentence.setLevel(sentenceRequest.getLevel());
        return sentenceRepository.save(newSentence);
    }

    // Lấy câu ngẫu nhiên theo level
    public List<Sentence> getRandomSentenceByLevel(Level level, int limit) {
        return sentenceRepository.findRandomByLevel(level.name(), limit);
    }

    // Tìm kiếm từ và lọc theo level
    public List<Sentence> searchSentences(Level level, String keyword) {
        return sentenceRepository.searchByLevelAndKeyword(level, keyword);
    }

    // Tạo 20 topic + từ khóa tương ứng
    public static final Map<String, List<String>> topicKeywords = new LinkedHashMap<>();

    static {
        topicKeywords.put("Travel", Arrays.asList("plane", "airport", "hotel", "trip", "ticket", "flight"));
        topicKeywords.put("Business", Arrays.asList("meeting", "office", "report", "money", "contract"));
        topicKeywords.put("Daily life", Arrays.asList("eat", "sleep", "home", "family", "friend"));
        topicKeywords.put("Education", Arrays.asList("school", "student", "teacher", "book", "exam"));
        topicKeywords.put("Health", Arrays.asList("doctor", "hospital", "medicine", "illness", "exercise"));
        topicKeywords.put("Technology", Arrays.asList("computer", "internet", "software", "AI", "phone"));
        topicKeywords.put("Sports", Arrays.asList("football", "basketball", "tennis", "game", "player"));
        topicKeywords.put("Food", Arrays.asList("restaurant", "cook", "meal", "drink", "recipe"));
        topicKeywords.put("Environment", Arrays.asList("pollution", "climate", "nature", "recycle", "earth"));
        topicKeywords.put("Entertainment", Arrays.asList("movie", "music", "game", "show", "actor"));
        topicKeywords.put("Shopping", Arrays.asList("buy", "store", "price", "discount", "clothes"));
        topicKeywords.put("Politics", Arrays.asList("government", "election", "law", "policy", "vote"));
        topicKeywords.put("Science", Arrays.asList("experiment", "research", "physics", "biology", "chemistry"));
        topicKeywords.put("Art", Arrays.asList("painting", "museum", "artist", "design", "sculpture"));
        topicKeywords.put("Finance", Arrays.asList("bank", "investment", "stock", "loan", "budget"));
        topicKeywords.put("History", Arrays.asList("war", "king", "ancient", "empire", "revolution"));
        topicKeywords.put("Transportation", Arrays.asList("car", "train", "bus", "bike", "subway"));
        topicKeywords.put("Weather", Arrays.asList("rain", "sun", "storm", "temperature", "forecast"));
        topicKeywords.put("Relationships", Arrays.asList("friend", "family", "love", "marriage", "relationship"));
        topicKeywords.put("Culture", Arrays.asList("festival", "tradition", "custom", "holiday", "celebration"));
    }

    // Lấy danh sách topic hiện có
    public Set<String> getAllTopics() {
        return topicKeywords.keySet();
    }

    // Lấy câu theo topic người dùng chọn
    public List<Sentence> getSentencesByTopic(String userTopic) {
        List<Sentence> sentences = sentenceRepository.findAll();
        List<Sentence> result = new ArrayList<>();

        for (Sentence s : sentences) {
            String text = (s.getEnglishSentence() + " " + s.getVietnameseTranslation()).toLowerCase();
            String detectedTopic = "General";

            for (Map.Entry<String, List<String>> entry : topicKeywords.entrySet()) {
                for (String keyword : entry.getValue()) {
                    if (text.contains(keyword.toLowerCase())) {
                        detectedTopic = entry.getKey();
                        break;
                    }
                }
                if (!detectedTopic.equals("General")) break;
            }

            if (detectedTopic.equalsIgnoreCase(userTopic)) {
                result.add(s);
            }
        }

        return result;
    }


    // Lấy ngẫu nhiên 1 câu theo topic người dùng chọn
    public Sentence getRandomSentenceByTopic(String userTopic) {
        List<Sentence> sentencesByTopic = getSentencesByTopic(userTopic);
        if (sentencesByTopic.isEmpty()) {
            return null;
        }
        Random random = new Random();
        return sentencesByTopic.get(random.nextInt(sentencesByTopic.size()));
    }


    // Download excel template
    public void exportSampleExcel(HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sample Sentences");

        // Header style
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        CellStyle highlightStyle = workbook.createCellStyle();
        Font highlightFont = workbook.createFont();
        highlightFont.setColor(IndexedColors.RED.getIndex());
        highlightFont.setBold(true);
        highlightStyle.setFont(highlightFont);
        highlightStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        highlightStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Tạo header
        Row headerRow = sheet.createRow(0);
        String[] headers = {"English Sentence", "Vietnamese Translation", "Level"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.autoSizeColumn(i);
        }

        // Dòng hướng dẫn
        Row guideRow = sheet.createRow(1);
        guideRow.createCell(0).setCellValue("Nhập câu tiếng Anh đầy đủ, tránh viết tắt");
        guideRow.createCell(1).setCellValue("Nhập nghĩa tiếng Việt chính xác, ngắn gọn");
        guideRow.createCell(2).setCellValue("Nhập y nguyên một trong các giá trị: BEGINNER, INTERMEDIATE, ADVANCED");
        for (int i = 0; i < 3; i++) {
            guideRow.getCell(i).setCellStyle(highlightStyle);
        }

        // Dòng ví dụ
        Row exampleRow = sheet.createRow(2);
        exampleRow.createCell(0).setCellValue("I am learning English.");
        exampleRow.createCell(1).setCellValue("Tôi đang học tiếng Anh.");
        exampleRow.createCell(2).setCellValue("BEGINNER");

        // Đóng băng
        sheet.createFreezePane(0, 2);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=sample_sentences.xlsx");
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
    }

    // Import excel file
    public List<Sentence> importFromExcel(MultipartFile file) throws Exception {
        List<Sentence> sentences = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Bỏ qua 3 dòng đầu
            for (int i = 3; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String englishSentence = getCellValueAsString(row.getCell(0));
                String vietnameseTranslation = getCellValueAsString(row.getCell(1));
                String levelStr = getCellValueAsString(row.getCell(2));

                if (englishSentence.isEmpty() && vietnameseTranslation.isEmpty() && levelStr.isEmpty()) {
                    continue;
                }

                Level level;
                try {
                    level = Level.valueOf(levelStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new Exception("Dòng " + (i+1) + ": Level không hợp lệ: " + levelStr);
                }

                Sentence sentence = new Sentence();
                sentence.setEnglishSentence(englishSentence);
                sentence.setVietnameseTranslation(vietnameseTranslation);
                sentence.setLevel(level);

                sentences.add(sentence);
            }

            return sentenceRepository.saveAll(sentences);
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf(cell.getNumericCellValue());
        if (cell.getCellType() == CellType.BOOLEAN) return String.valueOf(cell.getBooleanCellValue());
        return "";
    }

}
