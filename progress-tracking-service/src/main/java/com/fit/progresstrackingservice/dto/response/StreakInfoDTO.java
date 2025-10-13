package com.fit.progresstrackingservice.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreakInfoDTO {
    private String userId;
    private Integer currentStreak; // số ngày học liên tục hiện tại
    private Integer longestStreak; // streak dài nhất từng đạt được
    private String streakMessage; // message khuyến khích
}
