package com.fit.praticingservice.repository;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.entity.Sentence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SentenceRepository extends JpaRepository<Sentence, Long> {

    @Query(value = "SELECT * FROM sentences WHERE level = :level ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<Sentence> findRandomByLevel(@Param("level") String level, @Param("limit") int limit);

    @Query("SELECT s FROM Sentence s WHERE (:level IS NULL OR s.level = :level) AND (LOWER(s.englishSentence) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(s.vietnameseTranslation) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Sentence> searchByLevelAndKeyword(@Param("level") Level level, @Param("keyword") String keyword);

    // Lấy 1 câu ngẫu nhiên không phân biệt level
    @Query(value = "SELECT * FROM sentences ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    Sentence findRandomSentences();
}
