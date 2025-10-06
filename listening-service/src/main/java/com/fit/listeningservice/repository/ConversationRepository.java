package com.fit.listeningservice.repository;

import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.entity.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    Optional<Conversation> findByConversationNameAndTest(String conversationName, Test test);
    List<Conversation> findByTestId(Long testId);

    @Query("SELECT c FROM Conversation c WHERE LOWER(c.test.part) = LOWER(:part)")
    List<Conversation> findByPart(@Param("part") String part);
}
