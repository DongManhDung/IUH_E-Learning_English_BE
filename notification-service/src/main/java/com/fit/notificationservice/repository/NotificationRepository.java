package com.fit.notificationservice.repository;

import com.fit.notificationservice.constant.NotificationType;
import com.fit.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Tìm kiếm thông báo theo userId và sắp xếp theo thời gian tạo giảm dần
    List<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId);

    // Thông báo trong ngày hôm nay cho một userId cụ thể với loại thông báo cụ thể
    @Query("SELECT n FROM Notification n " +
            "WHERE n.userId = :userId " +
            "AND n.createdAt BETWEEN :startOfDay AND :endOfDay " +
            "AND n.notificationType = :notificationType " +
            "ORDER BY n.createdAt DESC")
    List<Notification> findTodayNotifications(
            @Param("userId") UUID userId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay,
            @Param("notificationType") NotificationType notificationType
    );
}
