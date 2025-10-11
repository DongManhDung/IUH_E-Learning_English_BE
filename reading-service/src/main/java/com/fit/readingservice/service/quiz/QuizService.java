package com.fit.readingservice.service.quiz;

import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.constant.SectionType;
import com.fit.readingservice.dto.quiz.QuestionRandomDTO;
import com.fit.readingservice.dto.quiz.request.AnswerRequestDTO;
import com.fit.readingservice.dto.quiz.request.AnswerResponseDTO;
import com.fit.readingservice.entity.Item;
import com.fit.readingservice.entity.Question;
import com.fit.readingservice.entity.Section;
import com.fit.readingservice.repository.QuestionRepository;
import com.fit.readingservice.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {
    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private SectionRepository sectionRepository;

    // Lấy random question theo part
    public List<QuestionRandomDTO> getRandomQuestionByPart(SectionTitle sectionTitle) {
        List<Section> sections;
        switch(sectionTitle) {
            case INCOMPLETE_SENTENCES:
            case TEXT_COMPLETION:
                sections = sectionRepository.findBySectionTitle(sectionTitle);
                break;
            case READING_COMPREHENSION:
                sections = sectionRepository.findBySectionTitle(SectionTitle.READING_COMPREHENSION);
                break;
            default:
                throw new RuntimeException("Invalid part");
        }

        if (sections.isEmpty()) throw new RuntimeException("No section found for: " + sectionTitle);

        List<QuestionRandomDTO> result = new ArrayList<>();

        if (sectionTitle == SectionTitle.READING_COMPREHENSION || sectionTitle == SectionTitle.TEXT_COMPLETION) {
            // Part 7 random 1 Item
            List<Item> items = sections.stream()
                    .flatMap(s -> s.getItems().stream())
                    .toList();
            Item item = items.get(new Random().nextInt(items.size()));

            for (Question q : item.getQuestions()) {
                QuestionRandomDTO dto = new QuestionRandomDTO();
                dto.setQuestionId(q.getId());
                dto.setSectionTitle(q.getItem().getSection().getSectionTitle());
                dto.setQuestionText(q.getQuestionText());
                dto.setOptions(q.getOptions());
                dto.setPassageText(item.getPassageText());
                result.add(dto);
                System.out.println("Options: " + q.getOptions());
            }
        } else {
            // Các part khác random 1 câu
            List<Question> allQuestions = sections.stream()
                    .flatMap(s -> s.getItems().stream())
                    .flatMap(i -> i.getQuestions().stream())
                    .toList();
            Question q = allQuestions.get(new Random().nextInt(allQuestions.size()));

            QuestionRandomDTO dto = new QuestionRandomDTO();
            dto.setQuestionId(q.getId());
            dto.setSectionTitle(q.getItem().getSection().getSectionTitle());
            dto.setQuestionText(q.getQuestionText());
            dto.setOptions(q.getOptions());
            result.add(dto);
        }

        return result;
    }

    // Kiểm tra kết quả theo question
    public AnswerResponseDTO checkAnswer(AnswerRequestDTO answerRequestDTO){
        Question q = questionRepository.findById(answerRequestDTO.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found"));

        boolean isCorrect = q.getCorrectAnswer().equalsIgnoreCase(answerRequestDTO.getSelectedAnswer());

        return new AnswerResponseDTO(isCorrect, q.getCorrectAnswer(), q.getExplanation());
    }


}
