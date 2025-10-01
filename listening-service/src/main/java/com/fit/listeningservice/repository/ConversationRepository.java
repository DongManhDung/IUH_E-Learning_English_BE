package com.fit.listeningservice.repository;

import com.fit.listeningservice.entity.Conversation;
import com.fit.listeningservice.entity.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    Optional<Conversation> findByConversationNameAndTest(String conversationName, Test test);
    List<Conversation> findByTestId(Long testId);
}
