package com.fit.listeningservice.service.processingdata;

import com.fit.listeningservice.constant.QuestionLevel;
import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.entity.PartContainer;
import com.fit.listeningservice.entity.Question;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.repository.ConversationRepository;
import com.fit.listeningservice.repository.PartContainerRepository;
import com.fit.listeningservice.repository.QuestionRepository;
import com.fit.listeningservice.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelUploadService {
    private final PartContainerRepository partContainerRepository;
    private final TestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final ConversationRepository conversationRepository;

    public void parseAndSave(MultipartFile file) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            boolean firstRow = true;
            for (Row row : sheet) {
                if (firstRow) {
                    firstRow = false;
                    continue;
                }

                if (row == null) continue;

                String partName = getCellValue(row.getCell(0));
                String testTitle = getCellValue(row.getCell(1));
                String convName = getCellValue(row.getCell(2));
                String convAudio = getCellValue(row.getCell(3));
                String questionText = getCellValue(row.getCell(4));
                String qAudio = getCellValue(row.getCell(5));
                String imageUrl = getCellValue(row.getCell(6));
                String levelStr = getCellValue(row.getCell(7));
                String choicesStr = getCellValue(row.getCell(8));
                String correctAnswer = getCellValue(row.getCell(9));
                String explanation = getCellValue(row.getCell(10));
                String transcript = getCellValue(row.getCell(11));
                String translation = getCellValue(row.getCell(12));

                if (partName == null || testTitle == null || questionText == null) {
                    continue;
                }

                QuestionLevel level = QuestionLevel.valueOf(levelStr.toUpperCase());

                List<String> choices = Arrays.stream(choicesStr.split(";"))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toList();

                PartContainer part = partContainerRepository.findByPart(partName)
                        .orElseGet(() -> partContainerRepository.save(
                                new PartContainer(null, partName, new ArrayList<>())
                        ));

                Test test = testRepository.findByTestTitleAndPartContainer(testTitle, part)
                        .orElseGet(() -> testRepository.save(
                                new Test(null, testTitle, partName, new ArrayList<>(), part)
                        ));

                Conversation conv = conversationRepository.findByConversationNameAndTest(convName, test)
                        .orElseGet(() -> conversationRepository.save(
                                new Conversation(null, convName, convAudio, new ArrayList<>(), test)
                        ));

                Question q = new Question();
                q.setQuestionText(questionText);
                q.setAudioUrl(qAudio);
                q.setImageUrl(imageUrl);
                q.setQuestionLevel(level);
                q.setChoices(choices);
                q.setCorrectAnswer(correctAnswer);
                q.setExplanation(explanation);
                q.setTranscript(transcript);
                q.setTranslation(translation);
                q.setConversation(conv);

                questionRepository.save(q);
            }
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return cell.getDateCellValue().toString();
            } else {
                return String.valueOf(cell.getNumericCellValue());
            }
        } else if (cell.getCellType() == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        } else {
            return null;
        }
    }
}
