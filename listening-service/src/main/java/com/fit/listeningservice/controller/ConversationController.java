package com.fit.listeningservice.controller;

import com.fit.listeningservice.dto.quizDTO.request.ConversationUpdateRequest;
import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.service.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/listening-service/api/conversation")
@RequiredArgsConstructor
public class ConversationController {
    private final ConversationService conversationService;

    // Hiển thị toàn bộ conversation
    @GetMapping("/all")
    public Iterable<Conversation> getAllConversations() {
        return conversationService.getAllConversations();
    }

    // Thêm conversation mới
    @PostMapping("/create")
    public Conversation createConversation(@RequestBody Conversation conversation, @RequestParam("testId") Long testId) {
        return conversationService.createConversation(conversation, testId);
    }

    // Hiển thị conversation theo id
    @GetMapping("/{id}")
    public Conversation getConversationById(@PathVariable("id") Long id) {
        return conversationService.getConversationById(id);
    }

    // Cập nhật conversation
    @PutMapping("/{id}")
    public Conversation updateConversation(@PathVariable("id") Long id, @RequestBody ConversationUpdateRequest request) {
        return conversationService.updateConversation(id, request);
    }

    // Xoá conversation
    @DeleteMapping("/{id}")
    public void deleteConversation(@PathVariable Long id) {
        conversationService.deleteConversation(id);
    }
}
