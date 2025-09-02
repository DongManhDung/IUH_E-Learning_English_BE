package com.fit.speakingservice.service;

import com.fit.speakingservice.constant.Level;
import com.fit.speakingservice.dto.TopicDTO;
import com.fit.speakingservice.entity.Topic;
import com.fit.speakingservice.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TopicService {
    private final TopicRepository topicRepository;

    // Lấy tất cả chủ đề
    public List<Topic> getAllTopics() {
        return topicRepository.findAll();
    }

    // Lấy chủ đề theo ID
    public Topic getTopicById(Long id) {
        return topicRepository.findById(id).orElseThrow(() -> new RuntimeException("Topic not found"));
    }

    // Tạo mới chủ đề
    public Topic createTopic(TopicDTO topicDTO) {
        Topic topic = new Topic();
        topic.setTopicName(topicDTO.getTopicName());
        topic.setTopicUrl(topicDTO.getTopicUrl());
        topic.setVideoTitle(topicDTO.getVideoTitle());
        topic.setVideoUrl(topicDTO.getVideoUrl());
        topic.setLevel(topicDTO.getLevel());
        return topicRepository.save(topic);
    }

    // Cập nhật chủ đề
    public Topic updateTopic(Long id, TopicDTO topicDTO) {
        Topic topic = getTopicById(id);
        topic.setTopicName(topicDTO.getTopicName());
        topic.setTopicUrl(topicDTO.getTopicUrl());
        topic.setVideoTitle(topicDTO.getVideoTitle());
        topic.setVideoUrl(topicDTO.getVideoUrl());
        topic.setLevel(topicDTO.getLevel());
        return topicRepository.save(topic);
    }

    // Xóa chủ đề
    public void deleteTopic(Long id) {
        topicRepository.deleteById(id);
    }

    // Tìm kiếm topic theo Level
    public List<Topic> getTopicsByLevel(Level level) {
        return topicRepository.findByLevel(level);
    }

    // Lấy tất cả topicName
    public List<String> getAllTopicNames() {
        return topicRepository.findAllTopicName();
    }
}
