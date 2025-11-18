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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class ExcelUploadService {

    private final PartContainerRepository partContainerRepository;
    private final TestRepository testRepository;
    private final ConversationRepository conversationRepository;
    private final QuestionRepository questionRepository;

    public void parseAndSave(MultipartFile file) throws IOException {

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {

            Sheet sheet = workbook.getSheetAt(0);

            boolean skipHeader = true;
            boolean skipGuide = true;
            int rowIndex = 0;

            for (Row row : sheet) {
                rowIndex++;
                if (skipHeader) { skipHeader = false; continue; }
                if (skipGuide) { skipGuide = false; continue; }

                try {
                    // read & normalize cells -> treat empty string as null
                    String partNumberRaw     = normalize(getCell(row, 0));
                    String testTitleRaw      = normalize(getCell(row, 1));
                    String conversationNameRaw = normalize(getCell(row, 2));
                    String questionTextRaw   = normalize(getCell(row, 3));
                    String qAudioRaw         = normalize(getCell(row, 4));
                    String imageUrlRaw       = normalize(getCell(row, 5));
                    String levelStrRaw       = normalize(getCell(row, 6));
                    String choicesStrRaw     = normalize(getCell(row, 7));
                    String correctAnswerRaw  = normalize(getCell(row, 8));
                    String explanationRaw    = normalize(getCell(row, 9));
                    String transcriptRaw     = normalize(getCell(row, 10));
                    String translationRaw    = normalize(getCell(row, 11));

                    // minimal validation: required fields
                    if (partNumberRaw == null || testTitleRaw == null || questionTextRaw == null) {
                        System.out.println("[Row " + rowIndex + "] skip: missing required field (part/testTitle/questionText)");
                        continue;
                    }

                    String partNumber = partNumberRaw.trim();
                    String testTitle = testTitleRaw.trim();
                    String conversationName = conversationNameRaw == null ? null : conversationNameRaw.trim();
                    String questionText = questionTextRaw.trim();
                    String qAudio = qAudioRaw;
                    String imageUrl = imageUrlRaw;
                    String levelStr = levelStrRaw;
                    String choicesStr = choicesStrRaw;
                    String correctAnswer = correctAnswerRaw;
                    String explanation = explanationRaw;
                    String transcript = transcriptRaw;
                    String translation = translationRaw;

                    // map part number -> part string
                    String resolvedPart = mapPartNumberToPartName(partNumber);

                    // validate conversationName rules
                    if ((partNumber.equals("1") || partNumber.equals("2"))
                            && conversationName != null && !conversationName.isBlank()) {
                        conversationName = "auto-conv::" + testTitle;
                    }
                    if (partNumber.equals("3") || partNumber.equals("4")) {
                        if (conversationName == null || conversationName.isBlank()) {
                            conversationName = "auto-conv::" + testTitle;
                        }
                    }

                    // -----------------------
                    // 1) FIND OR CREATE PART (saveAndFlush to ensure id)
                    // -----------------------
                    PartContainer part = partContainerRepository.findByPart(resolvedPart)
                            .orElseGet(() -> {
                                PartContainer pc = new PartContainer();
                                pc.setPart(resolvedPart);
                                pc.setTests(new ArrayList<>());
                                PartContainer saved = partContainerRepository.save(pc);
                                // ensure flushed quickly
                                partContainerRepository.flush();
                                return saved;
                            });

                    if (part.getTests() == null) part.setTests(new ArrayList<>());

                    // -----------------------
                    // 2) FIND OR CREATE TEST (saveAndFlush)
                    // -----------------------
                    Test test = testRepository.findByTestTitleAndPart(testTitle, resolvedPart).orElse(null);

                    if (test == null) {
                        test = new Test();
                        test.setTestTitle(testTitle);
                        test.setPart(resolvedPart);
                        test.setPartContainer(part);
                        test.setConversations(new ArrayList<>());

                        test = testRepository.saveAndFlush(test); // ensure persisted immediately with id
                        if (!part.getTests().contains(test)) part.getTests().add(test);

                        // also persist part update (so DB knows relation) and flush
                        partContainerRepository.saveAndFlush(part);
                    } else {
                        if (test.getConversations() == null) test.setConversations(new ArrayList<>());
                        boolean exists = false;
                        for (Test t : part.getTests()) {
                            if (t.getId() != null && t.getId().equals(test.getId())) { exists = true; break; }
                        }
                        if (!exists) {
                            part.getTests().add(test);
                            partContainerRepository.saveAndFlush(part);
                        }
                    }

                    // -----------------------
                    // 3) FIND OR CREATE CONVERSATION (saveAndFlush)
                    // -----------------------
                    Conversation conversation = null;

                    if (partNumber.equals("3") || partNumber.equals("4")) {
                        String convName = conversationName;
                        if (convName == null) convName = "auto-conv::" + test.getTestTitle();

                        conversation = conversationRepository.findByConversationNameAndTest(convName, test).orElse(null);

                        if (conversation == null) {
                            conversation = new Conversation();
                            conversation.setConversationName(convName);
                            conversation.setAudioUrl(null);
                            conversation.setTest(test);
                            conversation.setQuestions(new ArrayList<>());

                            conversation = conversationRepository.saveAndFlush(conversation);
                            if (test.getConversations() == null) test.setConversations(new ArrayList<>());
                            if (!test.getConversations().contains(conversation)) test.getConversations().add(conversation);
                            testRepository.saveAndFlush(test);
                        } else {
                            if (conversation.getQuestions() == null) conversation.setQuestions(new ArrayList<>());
                            boolean convExists = false;
                            if (test.getConversations() != null) {
                                for (Conversation c : test.getConversations()) {
                                    if (c.getId() != null && c.getId().equals(conversation.getId())) { convExists = true; break; }
                                }
                            }
                            if (!convExists) {
                                if (test.getConversations() == null) test.setConversations(new ArrayList<>());
                                test.getConversations().add(conversation);
                                testRepository.saveAndFlush(test);
                            }
                        }
                    } else {
                        // part 1 or 2 -> dummy conv per test
                        String dummyName = "auto-conv::" + test.getTestTitle();
                        conversation = conversationRepository.findByConversationNameAndTest(dummyName, test).orElse(null);
                        if (conversation == null) {
                            conversation = new Conversation();
                            conversation.setConversationName(dummyName);
                            conversation.setAudioUrl(null);
                            conversation.setTest(test);
                            conversation.setQuestions(new ArrayList<>());

                            conversation = conversationRepository.saveAndFlush(conversation);
                            if (test.getConversations() == null) test.setConversations(new ArrayList<>());
                            if (!test.getConversations().contains(conversation)) test.getConversations().add(conversation);
                            testRepository.saveAndFlush(test);
                        } else {
                            if (conversation.getQuestions() == null) conversation.setQuestions(new ArrayList<>());
                            boolean convExists = false;
                            if (test.getConversations() != null) {
                                for (Conversation c : test.getConversations()) {
                                    if (c.getId() != null && c.getId().equals(conversation.getId())) { convExists = true; break; }
                                }
                            }
                            if (!convExists) {
                                if (test.getConversations() == null) test.setConversations(new ArrayList<>());
                                test.getConversations().add(conversation);
                                testRepository.saveAndFlush(test);
                            }
                        }
                    }

                    // -----------------------
                    // 4) PARSE LEVEL & CHOICES
                    // -----------------------
                    QuestionLevel level;
                    try {
                        level = (levelStr == null) ? QuestionLevel.BEGINNER : QuestionLevel.valueOf(levelStr.trim().toUpperCase());
                    } catch (Exception e) {
                        level = QuestionLevel.BEGINNER;
                    }

                    List<String> choices = (choicesStr == null)
                            ? new ArrayList<>()
                            : Arrays.stream(choicesStr.split(";"))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .toList();

                    if (correctAnswer != null && !choices.contains(correctAnswer)) {
                        correctAnswer = choices.isEmpty() ? null : choices.get(0);
                    }

                    // -----------------------
                    // 5) CREATE & SAVE QUESTION
                    // -----------------------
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

                    // LINK
                    q.setConversation(conversation);
                    if (conversation.getQuestions() == null) conversation.setQuestions(new ArrayList<>());
                    conversation.getQuestions().add(q);

                    questionRepository.saveAndFlush(q);

                    System.out.println("[Row " + rowIndex + "] Imported -> part=" + resolvedPart
                            + " test=" + test.getTestTitle() + " (id=" + test.getId() + ")"
                            + " conv=" + conversation.getConversationName() + " (id=" + conversation.getId() + ")"
                            + " qId=" + (q.getId() == null ? "saved" : q.getId()));

                } catch (Exception ex) {
                    // log error for this row and continue (so bad row doesn't stop whole import)
                    System.err.println("[Row " + rowIndex + "] ERROR importing row: " + ex.getMessage());
                    ex.printStackTrace();
                }
            } // end for rows
        } // end try workbook
    }

    // helper: normalise empty -> null
    private String normalize(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    // helper to safely read a cell
    private String getCell(Row row, int index) {
        if (row == null) return null;
        Cell cell = row.getCell(index);
        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                double v = cell.getNumericCellValue();
                yield (v == (long) v) ? String.valueOf((long) v) : String.valueOf(v);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue();
                } catch (Exception ex) {
                    double v = cell.getNumericCellValue();
                    yield String.valueOf(v);
                }
            }
            default -> null;
        };
    }

    // map partNumber (1..4) to part string in PartContainer
    private String mapPartNumberToPartName(String n) {
        return switch (n) {
            case "1" -> "part-1-photos";
            case "2" -> "part-2-question-response";
            case "3" -> "part-3-conversations";
            case "4" -> "part-4-short-talks";
            default -> throw new IllegalArgumentException("Invalid part number: " + n);
        };
    }
}
