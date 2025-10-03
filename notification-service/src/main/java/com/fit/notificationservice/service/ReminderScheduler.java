package com.fit.notificationservice.service;

import com.fit.notificationservice.constant.NotificationType;
import com.fit.notificationservice.entity.LearningReminder;
import com.fit.notificationservice.repository.LearningReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class ReminderScheduler {
    private final NotificationService notificationService;
    private final LearningReminderRepository learningReminderRepository;

    // Chạy mỗi phút để kiểm tra lời nhắc học tập
    @Scheduled(cron = "0 * * * * *") // chạy mỗi phút
    public void checkReminders() {
        LocalTime now = LocalTime.now().withSecond(0).withNano(0);

        List<LearningReminder> reminders = learningReminderRepository.findByStartTimeAndActive(now, true);

        // List các câu gợi ý nhắc học
        List<String> messages = Arrays.asList(
                "Đến giờ học rồi, %s đã sẵn sàng cho %d phút bắt đầu cho hôm nay chưa nào ✨",
                "Đến giờ học rồi, %s ơi! Hôm nay thử tập trung %d phút xem sao nhé 📚",
                "Nào %s, %d phút học hành đầy năng lượng đang chờ bạn đó 💡",
                "Hey %s 👋, đã sẵn sàng dành %d phút để chinh phục kiến thức chưa?",
                "%s ơi, %d phút học tập hôm nay có thể tạo nên sự khác biệt lớn đó 🚀",
                "Đến lúc rồi! %s dành ra %d phút để trau dồi bản thân nhé ✨",
                "Học thôi nào %s! Chỉ cần %d phút mỗi ngày thôi là đủ để tiến bộ rồi 📖",
                "Nào %s, hãy biến %d phút học tập thành thói quen hàng ngày nhé! 🌟",
                "%s ơi, đừng quên dành ra %d phút để học hỏi điều mới mẻ mỗi ngày nhé! 🌈",
                "Đến giờ học rồi %s! Hãy dành ra %d phút để phát triển bản thân nhé! 💪",
                "Học thôi %s! Chỉ cần %d phút mỗi ngày thôi là đủ để tiến bộ rồi 📖"
        );

        Random random = new Random();

        for (LearningReminder r : reminders) {
            // Random 1 câu
            String template = messages.get(random.nextInt(messages.size()));
            String message = String.format(template, r.getUserName(), r.getDurationMinutes());

            notificationService.createNotification(
                    r.getUserId(),
                    r.getUserName(),
                    NotificationType.REMINDER,
                    message
            );
        }
        System.out.println(">>> checkReminders triggered at {}" + LocalDateTime.now());
    }
}
