package com.fit.speakingservice.service;

import com.fit.speakingservice.dto.DialogueDTO;
import com.fit.speakingservice.entity.Dialogue;
import com.fit.speakingservice.entity.Topic;
import com.fit.speakingservice.repository.DialogueRepository;
import com.fit.speakingservice.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DialogueService {
    private final DialogueRepository dialogueRepository;

    private final TopicRepository topicRepository;

    // Lấy danh sách dialogue theo topicId
    public List<Dialogue> getDialoguesByTopic(Long topicId) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
        return dialogueRepository.findByTopic(topic);
    }

    // Lấy chi tiết dialogue theo dialogueId
    public Dialogue getDialogueById(Long dialogueId) {
        return dialogueRepository.findById(dialogueId)
                .orElseThrow(() -> new RuntimeException("Dialogue not found"));
    }

    // Tạo mới một dialogue theo DTO
    public Dialogue createDialogue(Long topicId, DialogueDTO dialogueDTO){
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
        Dialogue dialogue = new Dialogue();
        dialogue.setTopic(topic);
        dialogue.setQuestionText(dialogueDTO.getQuestionText());
        dialogue.setQuestionAudioUrl(dialogueDTO.getQuestionAudioUrl());
        dialogue.setAnswerText(dialogueDTO.getAnswerText());
        dialogue.setAnswerAudioUrl(dialogueDTO.getAnswerAudioUrl());
        return dialogueRepository.save(dialogue);
    }

    // Cập nhật một dialogue theo DTO
    public Dialogue updateDialogue(Long dialogueId, DialogueDTO dialogueDTO){
        Dialogue dialogue = dialogueRepository.findById(dialogueId)
                .orElseThrow(() -> new RuntimeException("Dialogue not found"));
        dialogue.setQuestionText(dialogueDTO.getQuestionText());
        dialogue.setQuestionAudioUrl(dialogueDTO.getQuestionAudioUrl());
        dialogue.setAnswerText(dialogueDTO.getAnswerText());
        dialogue.setAnswerAudioUrl(dialogueDTO.getAnswerAudioUrl());
        return dialogueRepository.save(dialogue);
    }

    // Xóa một dialogue theo dialogueId
    public void deleteDialogue(Long dialogueId){
        Dialogue dialogue = dialogueRepository.findById(dialogueId)
                .orElseThrow(() -> new RuntimeException("Dialogue not found"));
        dialogueRepository.delete(dialogue);
    }
}
