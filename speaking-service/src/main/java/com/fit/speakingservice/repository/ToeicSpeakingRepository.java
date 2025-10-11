package com.fit.speakingservice.repository;

import com.fit.speakingservice.constant.QuestionType;
import com.fit.speakingservice.entity.ToeicSpeaking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ToeicSpeakingRepository extends JpaRepository<ToeicSpeaking, Long> {
    List<ToeicSpeaking> findByQuestionType(QuestionType questionType);
}
