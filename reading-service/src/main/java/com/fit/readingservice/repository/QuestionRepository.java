package com.fit.readingservice.repository;

import com.fit.readingservice.entity.Questions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Questions, Long> {
    @Query(value = "SELECT * FROM questions WHERE section_title = :sectionTitleValue ORDER BY RANDOM() LIMIT 33",nativeQuery = true)
    List<Questions> findRandomQuestionsBySectionTitle(String sectionTitleValue);
}
