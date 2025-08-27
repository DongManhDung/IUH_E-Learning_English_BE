package com.fit.praticingservice.service.word;

import com.fit.praticingservice.constant.PartOfSpeech;
import com.fit.praticingservice.dto.FlashcardDTO;
import com.fit.praticingservice.dto.request.WordRequest;
import com.fit.praticingservice.entity.Word;
import com.fit.praticingservice.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WordService {
    private final WordRepository wordRepository;

    // Hiển thị tất cả các từ
    public List<Word> getAllWords() {
        return wordRepository.findAll();
    }

    // Lấy từ theo ID
    public Word getWordById(Long id) {
        return wordRepository.findById(id).orElseThrow(() -> new RuntimeException("Word not found with id: " + id));
    }

    // Thêm từ mới
    public Word addNewWord(WordRequest wordRequest) {
        Word word = new Word();
        word.setName(wordRequest.getName());
        word.setPartOfSpeech(wordRequest.getPartOfSpeech());
        word.setPartOfSpeechVnTranslation(wordRequest.getPartOfSpeechVnTranslation());
        word.setMeaning(wordRequest.getMeaning());
        word.setExampleEng(wordRequest.getExampleEng());
        word.setExampleVn(wordRequest.getExampleVn());
        return wordRepository.save(word);
    }

    // Cập nhật từ
    public Word updateWord(Long id, WordRequest wordRequest) {
        Word existingWord = getWordById(id);
        existingWord.setName(wordRequest.getName());
        existingWord.setPartOfSpeech(wordRequest.getPartOfSpeech());
        existingWord.setPartOfSpeechVnTranslation(wordRequest.getPartOfSpeechVnTranslation());
        existingWord.setMeaning(wordRequest.getMeaning());
        existingWord.setExampleEng(wordRequest.getExampleEng());
        existingWord.setExampleVn(wordRequest.getExampleVn());
        return wordRepository.save(existingWord);
    }

    // Xoá từ
    public void deleteWord(Long id) {
        Word existingWord = getWordById(id);
        wordRepository.delete(existingWord);
    }

    // Tìm kiếm từ theo keyword
    public List<Word> searchWords(String keyword) {
        return wordRepository.findByNameContainingIgnoreCase(keyword);
    }

    // Lọc theo từ loại, bao gồm cả tìm kiếm theo bản dịch tiếng Việt
    public List<Word> getWordsByPartOfSpeech(String partOfSpeech) {
        return wordRepository.searchByPartOfSpeechOrVn(partOfSpeech);
    }

    // Tìm kiếm từ đúng 100%
    public Optional<Word> findExactWord(String name) {
        return wordRepository.findByName(name);
    }

    // Lấy ngẫu nhiên 1 từ làm flashcard
    public List<FlashcardDTO> getRandomFlashcard() {
        List<Word> randomWord = wordRepository.findRandomWord();

        if (randomWord == null) return null;

        return randomWord.stream()
                .map(word -> new FlashcardDTO(
                        word.getName(),
                        word.getPartOfSpeech().name(),
                        word.getPartOfSpeechVnTranslation(),
                        word.getMeaning(),
                        word.getExampleEng(),
                        word.getExampleVn()
                ))
                .collect(Collectors.toList());
    }
}
