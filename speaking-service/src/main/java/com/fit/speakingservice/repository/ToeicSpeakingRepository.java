package com.fit.speakingservice.repository;

import com.fit.speakingservice.constant.Level;
import com.fit.speakingservice.constant.QuestionType;
import com.fit.speakingservice.entity.ToeicSpeaking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ToeicSpeakingRepository extends JpaRepository<ToeicSpeaking, Long> {
    List<ToeicSpeaking> findByQuestionType(QuestionType questionType);
    Page<ToeicSpeaking> findByQuestionType(QuestionType questionType, Pageable pageable);
    Page<ToeicSpeaking> findByQuestionContentContainingIgnoreCase(String keyword, Pageable pageable);
    Page<ToeicSpeaking> findByQuestionLevel(Level level, Pageable pageable);
    Page<ToeicSpeaking> findByQuestionContentContainingIgnoreCaseAndQuestionType(String keyword, QuestionType questionType, Pageable pageable);
    Page<ToeicSpeaking> findByQuestionLevelAndQuestionType(Level level, QuestionType questionType, Pageable pageable);
}
