package com.fit.notificationservice.service;

import com.fit.notificationservice.constant.NotificationType;
import com.fit.notificationservice.entity.LearningReminder;
import com.fit.notificationservice.repository.LearningReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReminderScheduler {
    private final NotificationService notificationService;
    private final LearningReminderRepository learningReminderRepository;

    @Scheduled(cron = "0 * * * * *") // chạy mỗi phút
    public void checkReminders() {
        LocalTime now = LocalTime.now().withSecond(0).withNano(0);

        List<LearningReminder> reminders = learningReminderRepository.findByStartTimeAndActive(now, true);

        for (LearningReminder r : reminders) {
            notificationService.createNotification(
                    r.getUserId(),
                    r.getUserName(),
                    NotificationType.REMINDER,
                    "Đến giờ học rồi, " + r.getUserName() + " đã sẵn sàng cho " + r.getDurationMinutes() + " phút bắt đầu cho hôm nay chưa nào ✨"
            );
        }
    }
}
