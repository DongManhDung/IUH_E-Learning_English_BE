package com.fit.praticingservice.service;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.dto.request.SentenceRequest;
import com.fit.praticingservice.entity.Sentence;
import com.fit.praticingservice.repository.SentenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SentenceService {
    private final SentenceRepository sentenceRepository;

    // Lấy tất cả các câu
    public List<Sentence> getAllSentences() {
        return sentenceRepository.findAll();
    }

    // Lấy câu theo ID
    public Sentence getSentenceById(Long id) {
        return sentenceRepository.findById(id).orElseThrow(() -> new RuntimeException("Sentence not found"));
    }

    // Update câu
    public Sentence updateSentence(Long id, SentenceRequest sentenceRequest) {
        Sentence existingSentence = getSentenceById(id);
        existingSentence.setEnglishSentence(sentenceRequest.getEnglishSentence());
        existingSentence.setVietnameseTranslation(sentenceRequest.getVietnameseTranslation());
        existingSentence.setLevel(sentenceRequest.getLevel());
        return sentenceRepository.save(existingSentence);
    }

    // Xóa câu
    public void deleteSentence(Long id) {
        sentenceRepository.deleteById(id);
    }
    // Lấy các giá trị enum level
    public List<String> getAllLevels() {
        return List.of(Level.BEGINNER.getLevel(), Level.INTERMEDIATE.getLevel(), Level.ADVANCED.getLevel());
    }

    // Thêm câu mới
    public Sentence addSentence(SentenceRequest sentenceRequest) {
        Sentence newSentence = new Sentence();
        newSentence.setEnglishSentence(sentenceRequest.getEnglishSentence());
        newSentence.setVietnameseTranslation(sentenceRequest.getVietnameseTranslation());
        newSentence.setLevel(sentenceRequest.getLevel());
        return sentenceRepository.save(newSentence);
    }

    // Lấy câu ngẫu nhiên theo level
    public List<Sentence> getRandomSentenceByLevel(Level level, int limit) {
        return sentenceRepository.findRandomByLevel(level.name(), limit);
    }

    // Tìm kiếm từ và lọc theo level
    public List<Sentence> searchSentences(Level level, String keyword) {
        return sentenceRepository.searchByLevelAndKeyword(level, keyword);
    }

    


}
