package com.fit.praticingservice.service.grammar;

import com.fit.praticingservice.constant.GrammarCategory;
import com.fit.praticingservice.dto.request.GrammarRequest;
import com.fit.praticingservice.entity.Grammar;
import com.fit.praticingservice.repository.GrammarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GrammarService {
    private final GrammarRepository grammarRepository;

    // Lấy tất cả ngữ pháp
    public List<Grammar> getAllGrammar() {
        return grammarRepository.findAll();
    }

    // Lấy ngữ pháp theo ID
    public Grammar getGrammarById(Long id) {
        return grammarRepository.findById(id).orElse(null);
    }

    // Tạo mới ngữ pháp
    public Grammar createGrammar(GrammarRequest grammarRequest) {
        Grammar grammar = new Grammar();
        grammar.setGrammarCategory(grammarRequest.getGrammarCategory());
        grammar.setTitleVietnamse(grammarRequest.getTitleVietnamse());
        grammar.setTitleEnglish(grammarRequest.getTitleEnglish());
        grammar.setDescription(grammarRequest.getDescription());
        grammar.setStructure(grammarRequest.getStructure());
        grammar.setExample(grammarRequest.getExample());
        grammar.setSignal(grammarRequest.getSignal());
        grammar.setUsage(grammarRequest.getUsage());
        grammar.setNote(grammarRequest.getNote());
        grammar.setCommonMistake(grammarRequest.getCommonMistake());
        return grammarRepository.save(grammar);
    }

    // Cập nhật ngữ pháp
    public Grammar updateGrammar(Long id, GrammarRequest grammarRequest) {
        Grammar existingGrammar = grammarRepository.findById(id).orElse(null);
        if (existingGrammar != null) {
            existingGrammar.setGrammarCategory(grammarRequest.getGrammarCategory());
            existingGrammar.setTitleVietnamse(grammarRequest.getTitleVietnamse());
            existingGrammar.setTitleEnglish(grammarRequest.getTitleEnglish());
            existingGrammar.setDescription(grammarRequest.getDescription());
            existingGrammar.setStructure(grammarRequest.getStructure());
            existingGrammar.setExample(grammarRequest.getExample());
            existingGrammar.setSignal(grammarRequest.getSignal());
            existingGrammar.setUsage(grammarRequest.getUsage());
            existingGrammar.setNote(grammarRequest.getNote());
            existingGrammar.setCommonMistake(grammarRequest.getCommonMistake());
            return grammarRepository.save(existingGrammar);
        }
        return null;
    }

    // Xóa ngữ pháp
    public boolean deleteGrammar(Long id) {
        if (grammarRepository.existsById(id)) {
            grammarRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Tìm kiếm ngữ pháp theo từ khóa trong tiêu đề
    public List<Grammar> searchGrammarByKeyword(String keyword) {
        return grammarRepository.searchByKeyword(keyword);
    }

    // Phân loại theo grammarCategory
    public List<Grammar> getGrammarByCategory(String category) {
        return grammarRepository.findAll().stream()
                .filter(grammar -> grammar.getGrammarCategory().getDisplayName().equalsIgnoreCase(category))
                .toList();
    }

    // Lấy các dữ liệu grammarCategory có trong enum GrammarCategory
    public List<String> getAllGrammarCategories() {
        return List.of(GrammarCategory.TENSE.getDisplayName(), GrammarCategory.STATEMENT.getDisplayName()).stream()
                .toList();
    }


}
