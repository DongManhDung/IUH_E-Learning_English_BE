package com.fit.speakingservice.controller;

import com.fit.speakingservice.constant.Level;
import com.fit.speakingservice.dto.TopicDTO;
import com.fit.speakingservice.entity.Topic;
import com.fit.speakingservice.service.TopicService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/speaking-service/api/topics")
@RequiredArgsConstructor
public class TopicController {
    private final TopicService topicService;

    // Lấy tất cả chủ đề
    @GetMapping("/all")
    public List<Topic> getAllTopics() {
        return topicService.getAllTopics();
    }

    // Lấy chủ đề theo ID
    @GetMapping("/{id}")
    public Topic getTopicById(@PathVariable("id") Long id) {
        return topicService.getTopicById(id);
    }

    // Tạo mới chủ đề
    @PostMapping("/create")
    public Topic createTopic(@RequestBody TopicDTO topicDTO) {
        return topicService.createTopic(topicDTO);
    }

    // Cập nhật chủ đề
    @PutMapping("/update/{id}")
    public Topic updateTopic(@PathVariable("id") Long id, @RequestBody TopicDTO
    topicDTO) {
            return topicService.updateTopic(id, topicDTO);
    }

    // Xóa chủ đề
    @DeleteMapping("/delete/{id}")
    public void deleteTopic(@PathVariable("id") Long id) {
        topicService.deleteTopic(id);
    }

    // Tìm kiếm topic theo Level
    @GetMapping("/get-topics-by-level")
    public List<Topic> getTopics(@RequestParam("level") String level) {
        if (level != null) {
            Level enumLevel = Level.fromLevelName(level);
            return topicService.getTopicsByLevel(enumLevel);
        }
        return topicService.getAllTopics();
    }

    // Lấy tất cả topicName
    @GetMapping("/get-all-topic-names")
    public List<String> getAllTopicNames() {
        return topicService.getAllTopicNames();
    }
}
