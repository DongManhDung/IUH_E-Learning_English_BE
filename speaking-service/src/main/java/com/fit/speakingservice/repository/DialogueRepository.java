package com.fit.speakingservice.repository;

import com.fit.speakingservice.entity.Dialogue;
import com.fit.speakingservice.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DialogueRepository extends JpaRepository<Dialogue, Long> {
    List<Dialogue> findByTopic(Topic topic);
}
