package com.fit.listeningservice.service;

import com.fit.listeningservice.dto.ConversationDTO;
import com.fit.listeningservice.dto.PartDTO;
import com.fit.listeningservice.dto.QuestionDTO;
import com.fit.listeningservice.dto.TestDTO;
import com.fit.listeningservice.dto.quizDTO.PartContainerDTO;
import com.fit.listeningservice.dto.quizDTO.request.PartUpdateRequest;
import com.fit.listeningservice.entity.PartContainer;
import com.fit.listeningservice.repository.PartContainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PartContainerService {

    private final PartContainerRepository partContainerRepository;

    // Lấy hết nội dung mỗi part
    public List<PartContainerDTO> getAllPartsDetail() {
        List<PartContainer> parts = partContainerRepository.findAll();

        return parts.stream().map(part -> {
            PartContainerDTO partDTO = new PartContainerDTO();
            partDTO.setPart(part.getPart());
            partDTO.setTests(
                    part.getTests().stream().map(test -> {
                        TestDTO testDTO = new TestDTO();
                        testDTO.setTestTitle(test.getTestTitle());
                        testDTO.setConversations(
                                test.getConversations().stream().map(conv -> {
                                    ConversationDTO convDTO = new ConversationDTO();
                                    convDTO.setConversationName(conv.getConversationName());
                                    convDTO.setAudioUrl(conv.getAudioUrl());
                                    convDTO.setQuestions(
                                            conv.getQuestions().stream().map(q -> {
                                                QuestionDTO qDTO = new QuestionDTO();
                                                q.setId(q.getId());
                                                qDTO.setQuestionText(q.getQuestionText());
                                                qDTO.setAudioUrl(q.getAudioUrl());
                                                qDTO.setImageUrl(q.getImageUrl());
                                                qDTO.setQuestionLevel(q.getQuestionLevel());
                                                qDTO.setChoices(q.getChoices());
                                                qDTO.setCorrectAnswer(q.getCorrectAnswer());
                                                qDTO.setExplanation(q.getExplanation());
                                                qDTO.setTranscript(q.getTranscript());
                                                qDTO.setTranslation(q.getTranslation());
                                                return qDTO;
                                            }).collect(Collectors.toList())
                                    );
                                    return convDTO;
                                }).collect(Collectors.toList())
                        );
                        return testDTO;
                    }).collect(Collectors.toList())
            );
            return partDTO;
        }).collect(Collectors.toList());
    }

    // Sửa tên part
    public PartContainer updatePart(Long id, PartUpdateRequest request) {
        PartContainer part = partContainerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Part not found"));
        if (request.getPartName() != null) part.setPart(request.getPartName());
        return partContainerRepository.save(part);
    }

    // Tìm kiếm part theo id
    public PartContainerDTO getPartById(Long id) {
        PartContainer part = partContainerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Part not found"));

        PartContainerDTO partDTO = new PartContainerDTO();
        partDTO.setPart(part.getPart());
        partDTO.setTests(
                part.getTests().stream().map(test -> {
                    TestDTO testDTO = new TestDTO();
                    testDTO.setTestTitle(test.getTestTitle());
                    testDTO.setConversations(
                            test.getConversations().stream().map(conv -> {
                                ConversationDTO convDTO = new ConversationDTO();
                                convDTO.setConversationName(conv.getConversationName());
                                convDTO.setAudioUrl(conv.getAudioUrl());
                                convDTO.setQuestions(
                                        conv.getQuestions().stream().map(q -> {
                                            QuestionDTO qDTO = new QuestionDTO();
                                            q.setId(q.getId());
                                            qDTO.setQuestionText(q.getQuestionText());
                                            qDTO.setAudioUrl(q.getAudioUrl());
                                            qDTO.setImageUrl(q.getImageUrl());
                                            qDTO.setQuestionLevel(q.getQuestionLevel());
                                            qDTO.setChoices(q.getChoices());
                                            qDTO.setCorrectAnswer(q.getCorrectAnswer());
                                            qDTO.setExplanation(q.getExplanation());
                                            qDTO.setTranscript(q.getTranscript());
                                            qDTO.setTranslation(q.getTranslation());
                                            return qDTO;
                                        }).collect(Collectors.toList())
                                );
                                return convDTO;
                            }).collect(Collectors.toList())
                    );
                    return testDTO;
                }).collect(Collectors.toList())
        );
        return partDTO;
    }

    // Xóa part theo id
    public void deletePart(Long id) {
        PartContainer part = partContainerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Part not found"));
        partContainerRepository.delete(part);
    }
}
