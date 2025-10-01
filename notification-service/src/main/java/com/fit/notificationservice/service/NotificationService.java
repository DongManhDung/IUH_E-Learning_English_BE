package com.fit.notificationservice.service;

import com.fit.notificationservice.constant.NotificationType;
import com.fit.notificationservice.entity.Notification;
import com.fit.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    // Tạo mới một thông báo
    public void createNotification(UUID userId, String userName, NotificationType type, String message) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setUserName(userName);
        notification.setNotificationType(type);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }

    // Lấy tất cả thông báo của một người dùng
    public List<Notification> getUserNotifications(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // Thông báo trong ngày hôm nay cho một userId cụ thể với loại thông báo cụ thể
    public List<Notification> getTodayNotifications(UUID userId, NotificationType notificationType) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();             // 2025-09-26T00:00:00
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);        // 2025-09-26T23:59:59.999999999

        return notificationRepository.findTodayNotifications(userId, startOfDay, endOfDay, notificationType);
    }
}
