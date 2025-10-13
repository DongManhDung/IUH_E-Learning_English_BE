package com.fit.progresstrackingservice.dto.stats;

import lombok.*;

/**
 * DTO cho thống kê speaking
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticStatsDTO {

        private String userId;
        private Double averageAccuracy; // độ chính xác trung bình
        private Long completedCount; // số dialogue hoàn thành
        private Long totalTimeSeconds; // tổng thời gian speaking
        private Double highestAccuracy; // accuracy cao nhất
        private Double improvementTrend; // xu hướng cải thiện (30 ngày gần nhất)

}

