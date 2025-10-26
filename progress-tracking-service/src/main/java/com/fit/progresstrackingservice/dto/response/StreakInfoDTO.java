package com.fit.progresstrackingservice.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreakInfoDTO {
    private String userId;
    private Integer currentStreak; // số ngày học liên tục hiện tại
    private Integer longestStreak; // streak dài nhất từng đạt được
    private String streakMessage; // message khuyến khích
    private List<LocalDate> streakDates; // danh sách các ngày học trong streak hiện tại
    private Integer totalStudyMinutes; // tổng thời gian học trong streak (phút)
    private LocalDate streakStartDate; // ngày bắt đầu streak
    private LocalDate streakEndDate; // ngày kết thúc streak (gần nhất)
}
