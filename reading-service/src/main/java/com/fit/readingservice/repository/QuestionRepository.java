package com.fit.readingservice.repository;

import com.fit.readingservice.constant.QuestionLevel;
import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    @Query(value = "SELECT * FROM questions WHERE section_title = :sectionTitleValue ORDER BY RANDOM() LIMIT 33", nativeQuery = true)
    List<Question> findRandomQuestionsBySectionTitle(String sectionTitleValue);

    @Query("SELECT q FROM Question q WHERE q.id = :questionId AND q.item.id = :itemId")
    Question findQuestionByIdAndItemId(@Param("questionId") Long questionId, @Param("itemId") Long itemId);

    Page<Question> findBySectionTitle(String sectionTitle, Pageable pageable);

    Page<Question> findBySectionTitleAndLevel(String sectionTitle, QuestionLevel level, Pageable pageable);

    Page<Question> findByQuestionTextContainingIgnoreCase(
            String keyword,
            Pageable pageable
    );

    Page<Question> findBySectionTitleAndQuestionTextContainingIgnoreCase(
            String sectionTitle,
            String keyword,
            Pageable pageable
    );
}
