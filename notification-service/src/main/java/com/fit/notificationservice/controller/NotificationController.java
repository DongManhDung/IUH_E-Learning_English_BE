package com.fit.notificationservice.controller;

import com.fit.notificationservice.constant.NotificationType;
import com.fit.notificationservice.entity.Notification;
import com.fit.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/notification_service/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    // Lấy tất cả thông báo của một người dùng
    @GetMapping("/{userId}")
    public List<Notification> getUserNotifications(@PathVariable("userId") UUID userId) {
        return notificationService.getUserNotifications(userId);
    }

    // Lấy thông báo trong ngày hôm nay cho một userId cụ thể với loại thông báo cụ thể
    @GetMapping("/{userId}/today")
    public List<Notification> getTodayNotifications(
            @PathVariable("userId") UUID userId,
            @RequestParam(defaultValue = "REMINDER") NotificationType notificationType) {
        return notificationService.getTodayNotifications(userId, notificationType);
    }
}
