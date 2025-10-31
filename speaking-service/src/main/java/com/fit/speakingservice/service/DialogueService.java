package com.fit.speakingservice.service;

import com.fit.speakingservice.dto.DialogueDTO;
import com.fit.speakingservice.dto.response.AnswerResultDTO;
import com.fit.speakingservice.dto.response.WordResult;
import com.fit.speakingservice.entity.Dialogue;
import com.fit.speakingservice.entity.Topic;
import com.fit.speakingservice.repository.DialogueRepository;
import com.fit.speakingservice.repository.TopicRepository;
import com.fit.speakingservice.service.component.AssemblyAIClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DialogueService {
    private final DialogueRepository dialogueRepository;

    private final TopicRepository topicRepository;

    // Thêm AssemblyAIClient
    private final AssemblyAIClient assemblyAiClient;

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

    // Lấy ngẫu nhiên một dialogue từ một topic được chọn
    public Dialogue getRandomDialogueByTopicName(String topicName) {
        return dialogueRepository.findRandomByTopicName(topicName);
    }

    // Tập nói theo dialogueId đã chọn, có sử dụng Assembly AI để kiểm tra + trả về kết quả
    public AnswerResultDTO processAnswer(Long dialogueId, MultipartFile audioFile) {
        Dialogue dialogue = dialogueRepository.findById(dialogueId)
                .orElseThrow(() -> new RuntimeException("Dialogue not found"));

        String transcript = assemblyAiClient.transcribe(audioFile);

        return evaluateAnswer(dialogue, transcript);
    }

    // Đánh giá câu trả lời của người dùng so với câu trả lời đúng
    private AnswerResultDTO evaluateAnswer(Dialogue dialogue, String transcript) {
        String expectedNorm = dialogue.getAnswerText().toLowerCase().replaceAll("[^a-z ]", "").trim();
        String transcriptNorm = transcript.toLowerCase().replaceAll("[^a-z ]", "").trim();

        String[] expectedWords = expectedNorm.split("\\s+");
        String[] userWords = transcriptNorm.split("\\s+");

        List<WordResult> wordResults = new ArrayList<>();
        int correctCount = 0;

        for (int i = 0; i < expectedWords.length; i++) {
            boolean correct = i < userWords.length && expectedWords[i].equals(userWords[i]);
            if (correct) correctCount++;
            wordResults.add(new WordResult(expectedWords[i], correct, correct ? "green" : "red"));
        }

        double accuracy = ((double) correctCount / expectedWords.length) * 100;

        String feedback = wordResults.stream()
                .filter(w -> !w.isCorrect())
                .map(WordResult::getWord)
                .collect(Collectors.joining(", ", "Bạn phát âm sai từ: ", "."));

        AnswerResultDTO result = new AnswerResultDTO();
        result.setDialogueId(dialogue.getId());
        result.setExpectedAnswer(dialogue.getAnswerText());
        result.setQuestionText(dialogue.getQuestionText());
        result.setQuestionAudioUrl(dialogue.getQuestionAudioUrl());
        result.setUserTranscript(transcript);
        result.setAccuracyPercent(accuracy);
        result.setWordResults(wordResults);
        result.setFeedback(feedback);

        return result;
    }

    public String uploadAndTranscribeAudio(MultipartFile audioFile) {
        if (audioFile.isEmpty()) {
            throw new RuntimeException("File audio không được trống");
        }

        String transcript = assemblyAiClient.transcribe(audioFile);
        return transcript;
    }
}
