package com.fit.speakingservice.repository;

import com.fit.speakingservice.entity.Dialogue;
import com.fit.speakingservice.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DialogueRepository extends JpaRepository<Dialogue, Long> {
    List<Dialogue> findByTopic(Topic topic);

    // Lấy ngẫu nhiên một dialogue từ một topic được chọn
    @Query(value = """
            SELECT d.* FROM dialogues d
            JOIN topics t ON d.topic_id = t.id
            WHERE t.topic_name = :topicName
            ORDER BY RANDOM()
            LIMIT 1
            """, nativeQuery = true)
    Dialogue findRandomByTopicName(String topicName);
    @Query("SELECT d FROM Dialogue d WHERE d.id= :dialoquesId AND d.topic.id= :topicId")
    Optional<Dialogue> findDialogueByIdAndTopicId(@Param("dialoquesId") Long dialoquesId, @Param("topicId") Long topicId);




}
