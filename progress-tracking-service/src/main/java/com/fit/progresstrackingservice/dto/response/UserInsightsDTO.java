package com.fit.progresstrackingservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserInsightsDTO {
    private String userId;
    private String strongestSkill; // skill mạnh nhất
    private String weakestSkill; // skill yếu nhất cần cải thiện
    private String progressLevel; // Beginner, Elementary, Intermediate, Advanced, Expert
    private Double improvementTrend; // xu hướng cải thiện
    private String motivationalMessage; // lời động viên
    private java.util.List<String> recommendations; // danh sách khuyến nghị
    private Double totalStudyHours; // tổng giờ học
    private Double consistencyScore; // điểm consistency (0-100)
}
