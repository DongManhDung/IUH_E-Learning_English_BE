package com.fit.notificationservice.controller;

import com.fit.notificationservice.entity.LearningReminder;
import com.fit.notificationservice.repository.LearningReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/notification_service/api/learning_reminders")
@RequiredArgsConstructor
public class LearningReminderController {
    private final LearningReminderRepository learningReminderRepository;

    // Tạo mới một lời nhắc học tập
    @PostMapping("/create")
    public LearningReminder createReminder(@RequestBody LearningReminder reminder) {
        return learningReminderRepository.save(reminder);
    }

    // Lấy tất cả lời nhắc học tập của một người dùng
    @GetMapping("/{userId}")
    public List<LearningReminder> getReminders(@PathVariable("userId") UUID userId) {
        return learningReminderRepository.findAll()
                .stream()
                .filter(r -> r.getUserId().equals(userId))
                .toList();
    }
}
