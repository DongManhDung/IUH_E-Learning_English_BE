package com.fit.praticingservice.service.word;

import com.fit.praticingservice.dto.word.FlashcardDTO;
import com.fit.praticingservice.dto.request.WordRequest;
import com.fit.praticingservice.entity.Word;
import com.fit.praticingservice.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WordService {
    private final WordRepository wordRepository;

    // Hiển thị tất cả các từ
    public List<Word> getAllWords() {
        return wordRepository.findAll();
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

    // Lọc theo từ loại, bao gồm cả tìm kiếm theo bản dịch tiếng Việt
    public List<Word> getWordsByPartOfSpeech(String partOfSpeech) {
        return wordRepository.searchByPartOfSpeechOrVn(partOfSpeech);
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
                    "Nhập y chang loại từ 1 - trong 9: NOUN, VERB, ADJECTIVE, ADVERB, PRONOUN, PREPOSITION, CONJUNCTION, INTERJECTION, DETERMINER",
                    "Dịch loại từ sang tiếng Việt, ví dụ: Danh từ, Động từ",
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
            exampleRow.createCell(2).setCellValue("Danh từ");
            exampleRow.createCell(3).setCellValue("quả táo");
            exampleRow.createCell(4).setCellValue("I eat an apple every day.");
            exampleRow.createCell(5).setCellValue("Tôi ăn một quả táo mỗi ngày.");

            // Tự động chỉnh độ rộng cột
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ghi ra byte array
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            workbook.close();

            return out.toByteArray();
    }
}
