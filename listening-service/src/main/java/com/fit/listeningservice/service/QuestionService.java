package com.fit.listeningservice.service;

import com.fit.listeningservice.constant.QuestionLevel;
import com.fit.listeningservice.dto.PartDTO;
import com.fit.listeningservice.dto.QuestionDTO;
import com.fit.listeningservice.entity.Question;
import com.fit.listeningservice.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    //  Lấy danh sách ngẫu nhiên câu hỏi theo part và số lượng người dùng chọn
    public List<QuestionDTO> getRadomQuestions(String part, int limit){
        List<Question> questions = questionRepository.findQuestionByPart(part);
        Collections.shuffle(questions);
        return questions.stream().limit(limit)
                .map(q -> {
                    QuestionDTO questionDTO = new QuestionDTO();
                    questionDTO.setId(q.getId());
                    questionDTO.setQuestionText(q.getQuestionText());
                    questionDTO.setAudioUrl(q.getAudioUrl());
                    questionDTO.setImageUrl(q.getImageUrl());
                    questionDTO.setQuestionLevel(q.getQuestionLevel());
                    questionDTO.setChoices(q.getChoices());
                    questionDTO.setCorrectAnswer(q.getCorrectAnswer());
                    questionDTO.setExplanation(q.getExplanation());
                    questionDTO.setTranscript(q.getTranscript());
                    questionDTO.setTranslation(q.getTranslation());
                    return questionDTO;
                })
                .toList();
    }
    //  Lấy danh sách ngẫu nhiên câu hỏi theo level, part và số lượng người dùng chọn
    public List<PartDTO> getRandomQuestionsByLevel(QuestionLevel questionLevel, int limit){
        String[] parts = {"part-1-photos", "part-2-question-response", "part-3-conversations", "part-4-short-talks"};

        int perPart  = limit / parts.length;
        int remainder = limit % parts.length;

        List<PartDTO> result = new ArrayList<>();

        for(int i = 0; i < parts.length; i++){
//            Count chia đều
            int count = perPart + (i < remainder ? 1 : 0);
            String partName = parts[i];
            List<Question> questions = questionRepository.findQuestionsByPartAndLevel(parts[i], questionLevel);
            Collections.shuffle(questions);

            List<QuestionDTO> questionDTOS = questions.stream()
                    .limit(count)
                    .map(q -> {
                        QuestionDTO questionDTO = new QuestionDTO();
                        questionDTO.setId(q.getId());
                        questionDTO.setQuestionText(q.getQuestionText());
                        questionDTO.setAudioUrl(q.getAudioUrl());
                        questionDTO.setImageUrl(q.getImageUrl());
                        questionDTO.setQuestionLevel(q.getQuestionLevel());
                        questionDTO.setChoices(q.getChoices());
                        questionDTO.setCorrectAnswer(q.getCorrectAnswer());
                        questionDTO.setExplanation(q.getExplanation());
                        questionDTO.setTranscript(q.getTranscript());
                        questionDTO.setTranslation(q.getTranslation());
                        return questionDTO;
                    }).toList();

            PartDTO partDTO = new PartDTO();
            partDTO.setPartName(partName);
            partDTO.setQuestions(questionDTOS);

            result.add(partDTO);
        }
        Collections.shuffle(result);
        return result;
    }
}
