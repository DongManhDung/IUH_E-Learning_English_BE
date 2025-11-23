package com.fit.readingservice.service.dataProcessing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.readingservice.constant.QuestionLevel;
import com.fit.readingservice.constant.QuestionType;
import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.constant.SectionType;
import com.fit.readingservice.entity.Item;
import com.fit.readingservice.entity.Question;
import com.fit.readingservice.entity.ReadingContainer;
import com.fit.readingservice.entity.Section;
import com.fit.readingservice.repository.ItemRepository;
import com.fit.readingservice.repository.QuestionRepository;
import com.fit.readingservice.repository.ReadingContainerRepository;
import com.fit.readingservice.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DataProcessingService {
    private final ReadingContainerRepository readingContainerRepository;
    private final SectionRepository sectionRepository;
    private final ItemRepository itemRepository;
    private final QuestionRepository questionRepository;

//  Upload excel
    public void uploadReadingExcel(MultipartFile file) throws Exception {
        ReadingContainer container = new ReadingContainer();
        List<Section> sections = new ArrayList<>();
        container.setSections(sections);

        Map<SectionTitle, Section> sectionMap = new HashMap<>();

        try (InputStream is = file.getInputStream(); Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String passageNumber = getCellString(row.getCell(0));
                String passageTitle = getCellString(row.getCell(1));
                String passageText = getCellString(row.getCell(2));
                String sectionTitleStr = getCellString(row.getCell(3));
                String questionTypeStr = getCellString(row.getCell(4));
                String questionLevelStr = getCellString(row.getCell(5));
                String questionText = getCellString(row.getCell(6));
                String optionsStr = getCellString(row.getCell(7));
                String correctAnswer = getCellString(row.getCell(8));
                String explanation = getCellString(row.getCell(9));

                SectionTitle sectionTitle = SectionTitle.valueOf(sectionTitleStr);
                QuestionType questionType = QuestionType.valueOf(questionTypeStr);
                QuestionLevel questionLevel = QuestionLevel.valueOf(questionLevelStr);

                // Lấy hoặc tạo Section
                Section section = sectionMap.get(sectionTitle);
                if (section == null) {
                    section = new Section();
                    section.setSectionTitle(sectionTitle);
                    section.setType(sectionTitle == SectionTitle.INCOMPLETE_SENTENCES ?
                            SectionType.INCOMPLETE_SENTENCES:
                            sectionTitle == SectionTitle.TEXT_COMPLETION ?
                                    com.fit.readingservice.constant.SectionType.TEXT_COMPLETION :
                                    com.fit.readingservice.constant.SectionType.READING_COMPREHENSION
                    );
                    section.setReadingContainer(container);
                    section.setItems(new ArrayList<>());
                    sectionMap.put(sectionTitle, section);
                    sections.add(section);
                }

                // Lấy hoặc tạo Item
                List<Item> items = section.getItems();
                Item item = null;

                if (sectionTitle == SectionTitle.READING_COMPREHENSION) {
                    for (Item it : items) {
                        if (Objects.equals(it.getPassageNumber(), passageNumber)) {
                            item = it;
                            break;
                        }
                    }
                    if (item == null) {
                        item = new Item();
                        item.setPassageNumber(passageNumber);
                        item.setPassageTitle(passageTitle);
                        item.setPassageText(passageText);
                        item.setSection(section);
                        item.setQuestions(new ArrayList<>());
                        items.add(item);
                    }
                } else {
                    if (items.isEmpty()) {
                        item = new Item();
                        item.setSection(section);
                        item.setQuestions(new ArrayList<>());
                        items.add(item);
                    } else {
                        item = items.get(0);
                    }
                }

                // Tạo Question
                Question question = new Question();
                question.setQuestionNumber(passageNumber != null && !passageNumber.isEmpty() ? passageNumber : String.valueOf(i));
                question.setSectionTitle(sectionTitle.getValue());
                question.setType(questionType);
                question.setLevel(questionLevel);
                question.setQuestionText(questionText);
                question.setOptions(Arrays.asList(optionsStr.split(";")));
                question.setCorrectAnswer(correctAnswer);
                question.setExplanation(explanation);
                question.setItem(item);

                item.getQuestions().add(question);
            }

            readingContainerRepository.save(container);
        }
    }

    private String getCellString(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf((long) cell.getNumericCellValue());
        if (cell.getCellType() == CellType.BOOLEAN) return String.valueOf(cell.getBooleanCellValue());
        return "";
    }

//  Upload thủ công
    public ReadingContainer saveManualReading(ReadingContainer container) throws Exception {

    if (container.getSections() == null || container.getSections().isEmpty()) {
        throw new Exception("Sections cannot be empty");
    }

    Set<String> validSectionTitles = new HashSet<>();
    for (SectionTitle st : SectionTitle.values()) validSectionTitles.add(st.name());

    for (Section section : container.getSections()) {
        if (!validSectionTitles.contains(section.getSectionTitle().name())) {
            throw new Exception("Invalid sectionTitle: " + section.getSectionTitle());
        }

        List<Item> items = section.getItems();
        if (items == null || items.isEmpty()) {
            throw new Exception("Section " + section.getSectionTitle() + " must have at least one Item");
        }

        for (Item item : items) {
            List<Question> questions = item.getQuestions();
            if (questions == null || questions.isEmpty()) {
                throw new Exception("Item must have at least one Question");
            }

            for (Question q : questions) {
                // Validate enum
                try {
                    QuestionLevel.valueOf(q.getLevel().name());
                    QuestionType.valueOf(q.getType().name());
                } catch (IllegalArgumentException e) {
                    throw new Exception("Invalid QuestionLevel or QuestionType in question: " + q.getQuestionText());
                }

                // Validate correctAnswer trong options
                if (!q.getOptions().contains(q.getCorrectAnswer())) {
                    throw new Exception("correctAnswer '" + q.getCorrectAnswer() +
                            "' not in options for question: " + q.getQuestionText());
                }
            }
        }
    }

    return readingContainerRepository.save(container);
}

//  Sửa dữ liệu
public ReadingContainer updateReadingContainer(Long containerId, ReadingContainer updatedContainer) throws Exception {
    ReadingContainer existingContainer = readingContainerRepository.findById(containerId)
            .orElseThrow(() -> new Exception("ReadingContainer not found with id: " + containerId));

    // Loop qua sections
    for (Section updatedSection : updatedContainer.getSections()) {
        Section existingSection = existingContainer.getSections().stream()
                .filter(s -> s.getId().equals(updatedSection.getId()))
                .findFirst()
                .orElseThrow(() -> new Exception("Section not found: " + updatedSection.getId()));

        existingSection.setSectionTitle(updatedSection.getSectionTitle());
        existingSection.setType(updatedSection.getType());

        // Loop qua items (passages)
        for (Item updatedItem : updatedSection.getItems()) {
            Item existingItem = existingSection.getItems().stream()
                    .filter(i -> i.getId().equals(updatedItem.getId()))
                    .findFirst()
                    .orElseThrow(() -> new Exception("Item not found: " + updatedItem.getId()));

            existingItem.setPassageNumber(updatedItem.getPassageNumber());
            existingItem.setPassageTitle(updatedItem.getPassageTitle());
            existingItem.setPassageText(updatedItem.getPassageText());

            // Loop qua questions
            for (Question updatedQuestion : updatedItem.getQuestions()) {
                Question existingQuestion = existingItem.getQuestions().stream()
                        .filter(q -> q.getId().equals(updatedQuestion.getId()))
                        .findFirst()
                        .orElseThrow(() -> new Exception("Question not found: " + updatedQuestion.getId()));

                existingQuestion.setQuestionText(updatedQuestion.getQuestionText());
                existingQuestion.setOptions(updatedQuestion.getOptions());
                existingQuestion.setCorrectAnswer(updatedQuestion.getCorrectAnswer());
                existingQuestion.setExplanation(updatedQuestion.getExplanation());
                existingQuestion.setLevel(updatedQuestion.getLevel());
                existingQuestion.setType(updatedQuestion.getType());
                existingQuestion.setSectionTitle(updatedQuestion.getSectionTitle());

                // Validate correctAnswer
                if (!updatedQuestion.getOptions().contains(updatedQuestion.getCorrectAnswer())) {
                    throw new Exception("correctAnswer not in options for question: " + updatedQuestion.getId());
                }
            }
        }
    }

    return readingContainerRepository.save(existingContainer);
}

//  Các hàm Xoá dữ liệu
    @Transactional
    public void deleteQuestion(Long questionId) throws Exception {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new Exception("Question not found: " + questionId));
        questionRepository.delete(question);
    }

        @Transactional
        public void deleteItem(Long itemId) throws Exception {
            Item item = itemRepository.findById(itemId)
                    .orElseThrow(() -> new Exception("Item not found: " + itemId));
            itemRepository.delete(item);
        }

        @Transactional
        public void deleteSection(Long sectionId) throws Exception {
            Section section = sectionRepository.findById(sectionId)
                    .orElseThrow(() -> new Exception("Section not found: " + sectionId));
            sectionRepository.delete(section);
        }

        @Transactional
        public void deleteContainer(Long containerId) throws Exception {
            ReadingContainer container = readingContainerRepository.findById(containerId)
                    .orElseThrow(() -> new Exception("ReadingContainer not found: " + containerId));
            readingContainerRepository.delete(container);
        }
}
