package com.fit.listeningservice.service;

import com.fit.listeningservice.dto.quizDTO.request.ConversationUpdateRequest;
import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.repository.ConversationRepository;
import com.fit.listeningservice.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationService {
    private final ConversationRepository conversationRepository;
    private final TestRepository testRepository;

    // Cập nhật conversation
    public Conversation updateConversation(Long id, ConversationUpdateRequest request) {
        Conversation conv = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        if (request.getConversationName() != null) conv.setConversationName(request.getConversationName());
        if (request.getAudioUrl() != null) conv.setAudioUrl(request.getAudioUrl());

        if (request.getTestId() != null) {
            Test test = testRepository.findById(request.getTestId())
                    .orElseThrow(() -> new RuntimeException("Test not found"));
            conv.setTest(test);
        }

        return conversationRepository.save(conv);
    }
}
