package com.fit.speakingservice.repository;

import com.fit.speakingservice.constant.Level;
import com.fit.speakingservice.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
    // Tìm kiếm topic theo Level
    List<Topic> findByLevel(Level level);

    // Lấy tất cả topicName
    @Query("SELECT t.topicName FROM Topic t ORDER BY t.topicName ASC")
    List<String> findAllTopicName();
}
