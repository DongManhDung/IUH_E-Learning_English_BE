package com.fit.notificationservice.repository;

import com.fit.notificationservice.entity.LearningReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface LearningReminderRepository extends JpaRepository<LearningReminder, Long>
{
    // Tìm kiếm các nhắc nhở học tập theo thời gian bắt đầu và trạng thái hoạt động
    List<LearningReminder> findByStartTimeAndActive(LocalTime startTime, boolean active);

}
