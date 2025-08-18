package com.fit.listeningservice.service.quiz;

import com.fit.listeningservice.dto.quizDTO.QuizQuestionDTO;
import com.fit.listeningservice.dto.quizDTO.request.QuizAnswerRequest;
import com.fit.listeningservice.dto.quizDTO.response.QuizAnswerResponse;
import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.entity.Question;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.repository.QuestionRepository;
import com.fit.listeningservice.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class QuizService {
    private final QuestionRepository questionRepository;
    private final TestRepository testRepository;


    public List<QuizQuestionDTO> getRandomQuestion(String part){
        if(part.equals("part-1-photos") || part.equals("part-2-question-response")){
            //  Lấy ra 1 câu hỏi ngẫu nhiên theo part
            List<Question> questions = questionRepository.findAll()
                    .stream()
                    .filter(q -> q.getConversation().getTest().getPartContainer().getPart().equalsIgnoreCase(part)
                    ).toList();

            if(questions.isEmpty()){
                throw new RuntimeException("No questions found for part " + part);
            }

            Question q = questions.get(new Random().nextInt(questions.size()));

            return List.of(new QuizQuestionDTO(
                    q.getId(),
                    part,
                    null,
                    q.getQuestionText(),
                    q.getAudioUrl(),
                    q.getImageUrl(),
                    q.getChoices()
            ));

        } else if (part.equals("part-3-conversations") || part.equals("part-4-short-talks")){
            List<Test> tests = testRepository.findAll()
                    .stream()
                    .filter(t -> t.getPartContainer().getPart().equalsIgnoreCase(part))
                    .toList();

            Test test = tests.get(new Random().nextInt(tests.size()));
            Conversation conversation = test.getConversations()
                    .get(new Random().nextInt(test.getConversations().size()));
            return conversation.getQuestions()
                    .stream()
                    .map(q -> new QuizQuestionDTO(
                            q.getId(),
                            part,
                            conversation.getConversationName(),
                            q.getQuestionText(),
                            q.getAudioUrl(),
                            q.getImageUrl(),
                            q.getChoices()

                    )).toList();
        } else {
            throw new RuntimeException("Part not supported");
        }
    }

    public QuizAnswerResponse checkAnswer(QuizAnswerRequest quizAnswerRequest){
        Question q = questionRepository.findById(quizAnswerRequest.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question Not Found"));

        boolean isCorrect = q.getCorrectAnswer().equalsIgnoreCase(quizAnswerRequest.getChosenAnswer());

        return new QuizAnswerResponse(
                isCorrect,
                quizAnswerRequest.getChosenAnswer(),
                q.getCorrectAnswer(),
                q.getTranscript(),
                q.getTranslation()
        );
    }
}
