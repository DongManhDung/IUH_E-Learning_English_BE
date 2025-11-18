package com.fit.listeningservice.service;

import com.fit.listeningservice.dto.quizDTO.request.ConversationUpdateRequest;
import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.entity.Test;
import com.fit.listeningservice.repository.ConversationRepository;
import com.fit.listeningservice.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConversationService {
    private final ConversationRepository conversationRepository;
    private final TestRepository testRepository;

    // Thêm conversation mới
    @Transactional
    public Conversation createConversation(Conversation conversation, Long testId) {
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found"));
        conversation.setTest(test);
        return conversationRepository.save(conversation);
    }

    // Cập nhật conversation
    public Conversation updateConversation(Long id, ConversationUpdateRequest request) {
        Conversation conv = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        if (request.getConversationName() != null) conv.setConversationName(request.getConversationName());
        if (request.getAudioUrl() != null) conv.setAudioUrl(request.getAudioUrl());

        return conversationRepository.save(conv);
    }

    // Hiển thị conversation theo id
    public Conversation getConversationById(Long id) {
        return conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
    }

    // Xoá conversation
    public void deleteConversation(Long id) {
        Conversation conv = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        conversationRepository.delete(conv);
    }

    // Lấy toàn bộ conversation
    public Iterable<Conversation> getAllConversations() {
        return conversationRepository.findAll();
    }
}
