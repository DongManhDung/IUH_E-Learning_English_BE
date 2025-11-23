package com.fit.listeningservice.repository;

import com.fit.listeningservice.constant.QuestionLevel;
import com.fit.listeningservice.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    @Query("SELECT q FROM Question q " +
            " JOIN q.conversation c " +
            " JOIN c.test t " +
            " JOIN t.partContainer p " +
            " WHERE p.part = :part")
    List<Question> findQuestionByPart(String part);

    @Query("SELECT q FROM Question q " +
            " JOIN q.conversation c " +
            " JOIN c.test t " +
            " JOIN t.partContainer p " +
            " WHERE p.part = :part")
    List<Question> findAllByPart(@Param("part") String part);

    @Query("SELECT q FROM Question q " +
            " JOIN q.conversation c " +
            " JOIN c.test t " +
            " JOIN t.partContainer p " +
            " WHERE p.part = :part AND t.id = :testId")
    List<Question> findAllByPartAndTestId(@Param("part") String part,
                                          @Param("testId") Long testId);


    @Query("SELECT q FROM Question q " +
            " JOIN q.conversation c " +
            " JOIN c.test t " +
            " JOIN t.partContainer p " +
            " WHERE t.id = :testId AND p.part = :part AND q.questionLevel = :level")
    List<Question> findQuestionsByTestAndPartAndLevel(Long testId, String part, QuestionLevel level);

    @Query(" SELECT q FROM Question q " +
            " JOIN q.conversation c " +
            " JOIN c.test t " +
            " JOIN t.partContainer p " +
            " WHERE p.part = :part AND q.questionLevel = :questionLevel ")
    List<Question> findQuestionsByPartAndLevel(String part, QuestionLevel questionLevel);


    @Query(value = "SELECT * FROM question ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    Question findRandomQuestion();

    @Query("SELECT q FROM Question q " +
            " JOIN q.conversation c " +
            " JOIN c.test t " +
            " JOIN t.partContainer p " +
            " WHERE t.id = :testId AND p.part = :part")
    List<Question> findQuestionsByTestAndPart(String part, Long testId);

}
