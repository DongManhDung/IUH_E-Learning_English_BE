package com.fit.praticingservice.service.word;

import com.fit.praticingservice.constant.PartOfSpeech;
import com.fit.praticingservice.dto.word.FlashcardDTO;
import com.fit.praticingservice.dto.request.WordRequest;
import com.fit.praticingservice.entity.Word;
import com.fit.praticingservice.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WordService {
    private final WordRepository wordRepository;

    // Hiển thị tất cả các từ
    public List<Word> getAllWords() {
        return wordRepository.findAll();
    }

    // Hiển thị tất cả các từ với phân trang
    public Page<Word> getAllWordsWithPagination(int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return wordRepository.findAll(pageable);
    }

    // Lấy từ theo ID
    public Word getWordById(Long id) {
        return wordRepository.findById(id).orElseThrow(() -> new RuntimeException("Word not found with id: " + id));
    }

    // Thêm từ mới
    public Word addNewWord(WordRequest wordRequest) {
        Word word = new Word();
        word.setName(wordRequest.getName());
        word.setPartOfSpeech(wordRequest.getPartOfSpeech());
        word.setPartOfSpeechVnTranslation(wordRequest.getPartOfSpeechVnTranslation());
        word.setMeaning(wordRequest.getMeaning());
        word.setExampleEng(wordRequest.getExampleEng());
        word.setExampleVn(wordRequest.getExampleVn());
        return wordRepository.save(word);
    }

    // Cập nhật từ
    public Word updateWord(Long id, WordRequest wordRequest) {
        Word existingWord = getWordById(id);
        existingWord.setName(wordRequest.getName());
        existingWord.setPartOfSpeech(wordRequest.getPartOfSpeech());
        existingWord.setPartOfSpeechVnTranslation(wordRequest.getPartOfSpeechVnTranslation());
        existingWord.setMeaning(wordRequest.getMeaning());
        existingWord.setExampleEng(wordRequest.getExampleEng());
        existingWord.setExampleVn(wordRequest.getExampleVn());
        return wordRepository.save(existingWord);
    }

    // Xoá từ
    public void deleteWord(Long id) {
        Word existingWord = getWordById(id);
        wordRepository.delete(existingWord);
    }

    // Tìm kiếm từ theo keyword
    public List<Word> searchWords(String keyword) {
        return wordRepository.findByNameContainingIgnoreCase(keyword);
    }

    // Tìm kiếm từ theo keyword với phân trang
    public Page<Word> searchWordsWithPagination(String keyword, int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return wordRepository.findByNameContainingIgnoreCase(keyword, pageable);
    }

    // Lấy tất cả các part of speech (enum và giá trị tiếng Việt)
    public List<Map<String, String>> getAllPartOfSpeech() {
        List<Map<String, String>> partOfSpeechList = new ArrayList<>();
        for (PartOfSpeech pos : PartOfSpeech.values()) {
            Map<String, String> posMap = new HashMap<>();
            posMap.put("enum", pos.name());
            posMap.put("displayName", pos.getDisplayName());
            posMap.put("vietnameseTranslation", pos.getVietnameseTranslation());
            partOfSpeechList.add(posMap);
        }
        return partOfSpeechList;
    }

    // Lọc theo từ loại, bao gồm cả tìm kiếm theo bản dịch tiếng Việt
    public List<Word> getWordsByPartOfSpeech(String partOfSpeech) {
        return wordRepository.searchByPartOfSpeechOrVn(partOfSpeech);
    }

    // Lọc theo từ loại với phân trang
    public Page<Word> getWordsByPartOfSpeechWithPagination(String partOfSpeech, int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // Chuyển đổi string sang enum nếu cần
        PartOfSpeech pos;
        try {
            pos = PartOfSpeech.valueOf(partOfSpeech.toUpperCase());
            return wordRepository.findByPartOfSpeech(pos, pageable);
        } catch (IllegalArgumentException e) {
            // Nếu không phải enum hợp lệ, tìm theo bản dịch tiếng Việt
            return wordRepository.searchByPartOfSpeechOrVnWithPagination(partOfSpeech, pageable);
        }
    }

    // Tìm kiếm từ đúng 100%
    public Optional<Word> findExactWord(String name) {
        return wordRepository.findByName(name);
    }

    // Lấy ngẫu nhiên 1 từ làm flashcard
    public List<FlashcardDTO> getRandomFlashcard() {
        List<Word> randomWord = wordRepository.findRandomWord();

        if (randomWord == null) return null;

        return randomWord.stream()
                .map(word -> new FlashcardDTO(
                        word.getId(),
                        word.getName(),
                        word.getPartOfSpeech().name(),
                        word.getPartOfSpeechVnTranslation(),
                        word.getMeaning(),
                        word.getExampleEng(),
                        word.getExampleVn()
                ))
                .collect(Collectors.toList());
    }

    // Tạo excel mẫu
    public byte[] generateWordTemplate() throws Exception {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Word Template");

            // Tạo header
            String[] headers = {"Từ (name)", "Loại từ (part_of_speech)",
                    "Dịch loại từ (part_of_speech_vn_translation)",
                    "Nghĩa tiếng Việt (meaning)",
                    "Ví dụ tiếng Anh (example_eng)",
                    "Ví dụ tiếng Việt (example_vn)"};

            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Tạo dòng hướng dẫn (highlight)
            Row guideRow = sheet.createRow(1);
            CellStyle guideStyle = workbook.createCellStyle();
            guideStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            guideStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            guideStyle.setWrapText(true);

            String[] guides = {
                    "Nhập từ vựng tiếng Anh, ví dụ: apple, run",
                    "Chọn loại từ từ dropdown list",
                    "Cột này tự động điền, KHÔNG ĐƯỢC chỉnh sửa",
                    "Nghĩa tiếng Việt của từ",
                    "Ví dụ câu tiếng Anh minh họa từ",
                    "Dịch ví dụ tiếng Anh sang tiếng Việt"
            };

            for (int i = 0; i < guides.length; i++) {
                Cell cell = guideRow.createCell(i);
                cell.setCellValue(guides[i]);
                cell.setCellStyle(guideStyle);
            }

            // Tạo 1 dòng ví dụ minh họa thực tế
            Row exampleRow = sheet.createRow(2);
            exampleRow.createCell(0).setCellValue("apple");
            exampleRow.createCell(1).setCellValue("NOUN");
            // Cột 2 sẽ có formula, tạo sau
            exampleRow.createCell(3).setCellValue("quả táo");
            exampleRow.createCell(4).setCellValue("I eat an apple every day.");
            exampleRow.createCell(5).setCellValue("Tôi ăn một quả táo mỗi ngày.");

            // Tạo dropdown list cho cột loại từ (cột B, index 1)
            DataValidationHelper validationHelper = sheet.getDataValidationHelper();
            DataValidationConstraint constraint = validationHelper.createExplicitListConstraint(
                new String[]{"NOUN", "VERB", "ADJECTIVE", "ADVERB", "PRONOUN", "PREPOSITION", "CONJUNCTION", "INTERJECTION", "DETERMINER"}
            );
            // Áp dụng cho 1000 dòng (từ dòng 2 trở đi - bao gồm cả example row, vì 0,1 là header, guide)
            CellRangeAddressList addressList = new CellRangeAddressList(2, 1000, 1, 1);
            DataValidation dataValidation = validationHelper.createValidation(constraint, addressList);
            dataValidation.setShowErrorBox(true);
            dataValidation.setErrorStyle(DataValidation.ErrorStyle.STOP);
            dataValidation.createErrorBox("Lỗi nhập liệu", "Vui lòng chọn một loại từ hợp lệ từ dropdown list.");
            sheet.addValidationData(dataValidation);

            // Tạo formula tự động điền cột dịch loại từ (cột C, index 2) - BẮT ĐẦU TỪ DÒNG 2
            // POI: rowIdx=2 tương ứng với Excel row 3 (vì Excel bắt đầu từ 1)
            // Formula cần tham chiếu đúng dòng Excel: rowIdx+1
            for (int rowIdx = 2; rowIdx <= 1000; rowIdx++) {
                Row row = sheet.getRow(rowIdx);
                if (row == null) {
                    row = sheet.createRow(rowIdx);
                }
                Cell cell = row.createCell(2);
                int excelRowNum = rowIdx + 1; // Chuyển POI index sang Excel row number
                String formula = String.format(
                    "IF(B%d=\"NOUN\",\"Danh từ\",IF(B%d=\"VERB\",\"Động từ\",IF(B%d=\"ADJECTIVE\",\"Tính từ\",IF(B%d=\"ADVERB\",\"Trạng từ\",IF(B%d=\"PRONOUN\",\"Đại từ\",IF(B%d=\"PREPOSITION\",\"Giới từ\",IF(B%d=\"CONJUNCTION\",\"Liên từ\",IF(B%d=\"INTERJECTION\",\"Thán từ\",IF(B%d=\"DETERMINER\",\"Hạn định từ\",\"\")))))))))",
                    excelRowNum, excelRowNum, excelRowNum, excelRowNum, excelRowNum, excelRowNum, excelRowNum, excelRowNum, excelRowNum
                );
                cell.setCellFormula(formula);
            }

            // Bảo vệ cột dịch loại từ (cột C) không cho chỉnh sửa
            CellStyle lockedStyle = workbook.createCellStyle();
            lockedStyle.setLocked(true);
            lockedStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            lockedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            // Áp dụng style cho cột C (từ dòng 1 để bao gồm guide row và example row)
            for (int rowIdx = 1; rowIdx <= 1000; rowIdx++) {
                Row row = sheet.getRow(rowIdx);
                if (row == null) {
                    row = sheet.createRow(rowIdx);
                }
                Cell cell = row.getCell(2);
                if (cell == null) {
                    cell = row.createCell(2);
                }
                cell.setCellStyle(lockedStyle);
            }

            // Unlock các cột khác
            CellStyle unlockedStyle = workbook.createCellStyle();
            unlockedStyle.setLocked(false);
            
            for (int rowIdx = 2; rowIdx <= 1000; rowIdx++) {
                Row row = sheet.getRow(rowIdx);
                if (row == null) {
                    row = sheet.createRow(rowIdx);
                }
                for (int colIdx = 0; colIdx < headers.length; colIdx++) {
                    if (colIdx != 2) { // Bỏ qua cột C
                        Cell cell = row.getCell(colIdx);
                        if (cell == null) {
                            cell = row.createCell(colIdx);
                        }
                        cell.setCellStyle(unlockedStyle);
                    }
                }
            }

            // Bảo vệ sheet nhưng cho phép chọn ô và format
            sheet.protectSheet("password");

            // Tự động chỉnh độ rộng cột
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            sheet.createFreezePane(0, 2);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            workbook.close();

            return out.toByteArray();
    }


    // Import excel file
    public List<Word> importExcel(MultipartFile file) throws Exception {
        List<Word> wordList = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Bỏ 2 dòng đầu (header và guide), bắt đầu từ dòng 2 (example row)
            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String name = getCellValue(row.getCell(0));
                String partOfSpeechStr = getCellValue(row.getCell(1));
                String partOfSpeechVn = getCellValue(row.getCell(2));
                String meaning = getCellValue(row.getCell(3));
                String exampleEng = getCellValue(row.getCell(4));
                String exampleVn = getCellValue(row.getCell(5));

                // Validation cơ bản: bỏ qua các dòng trống hoặc thiếu name/partOfSpeech
                if (name == null || name.isEmpty() || partOfSpeechStr == null || partOfSpeechStr.isEmpty())
                    continue;

                PartOfSpeech partOfSpeech;
                try {
                    partOfSpeech = PartOfSpeech.valueOf(partOfSpeechStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    // Nếu loại từ không hợp lệ, bỏ qua dòng này
                    continue;
                }

                Word word = new Word();
                word.setName(name.trim());
                word.setPartOfSpeech(partOfSpeech);
                word.setPartOfSpeechVnTranslation(partOfSpeechVn != null ? partOfSpeechVn.trim() : "");
                word.setMeaning(meaning != null ? meaning.trim() : "");
                word.setExampleEng(exampleEng != null ? exampleEng.trim() : "");
                word.setExampleVn(exampleVn != null ? exampleVn.trim() : "");

                wordList.add(word);
            }

            // Lưu vào database
            return wordRepository.saveAll(wordList);
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf(cell.getNumericCellValue());
        if (cell.getCellType() == CellType.BOOLEAN) return String.valueOf(cell.getBooleanCellValue());
        return null;
    }

}
