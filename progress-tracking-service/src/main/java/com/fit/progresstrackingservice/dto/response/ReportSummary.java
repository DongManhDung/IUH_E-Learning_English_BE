package com.fit.progresstrackingservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportSummary {
    private Integer totalStudyDays; // số ngày học trong kỳ báo cáo
    private Long totalStudyTimeMinutes; // tổng thời gian học
    private Long totalSessionsCompleted; // tổng session hoàn thành
    private Double averageAccuracy; // accuracy trung bình
    private Double improvementPercentage; // tỉ lệ cải thiện so với kỳ trước
    private String mostActiveSkill; // skill học nhiều nhất
    private String mostImprovedSkill; // skill cải thiện nhiều nhất
}
