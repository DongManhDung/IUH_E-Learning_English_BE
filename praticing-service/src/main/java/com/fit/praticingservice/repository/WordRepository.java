package com.fit.praticingservice.repository;

import com.fit.praticingservice.constant.PartOfSpeech;
import com.fit.praticingservice.entity.Word;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WordRepository extends JpaRepository<Word, Long> {

    // Tìm kiếm từ theo keyword (không phân biệt hoa thường)
    List<Word> findByNameContainingIgnoreCase(String keyword);
    
    // Tìm kiếm từ theo keyword với phân trang
    Page<Word> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    // Lọc theo part of speech với phân trang
    Page<Word> findByPartOfSpeech(PartOfSpeech partOfSpeech, Pageable pageable);

    // Tìm kiếm theo cả enum và bản dịch tiếng Việt với phân trang
    @Query("SELECT w FROM Word w " +
            "WHERE LOWER(w.partOfSpeech) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR LOWER(w.partOfSpeechVnTranslation) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Word> searchByPartOfSpeechOrVnWithPagination(@Param("keyword") String keyword, Pageable pageable);

    // Tìm kiếm theo cả enum và bản dịch tiếng Việt, không phân biệt hoa thường
    @Query("SELECT w FROM Word w " +
            "WHERE LOWER(w.partOfSpeech) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR LOWER(w.partOfSpeechVnTranslation) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Word> searchByPartOfSpeechOrVn(@Param("keyword") String keyword);

    // Tìm kiếm từ đúng 100%
    Optional<Word> findByName(String name);

    // Lấy ngẫu nhiên 1 từ làm flashcard
    @Query(value = "SELECT * FROM words ORDER BY RANDOM() LIMIT 15", nativeQuery = true)
    List<Word> findRandomWord();
}
