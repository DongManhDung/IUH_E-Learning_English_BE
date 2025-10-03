package com.fit.progresstrackingservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Response chứa báo cáo tiến độ theo thời gian
 * Hiển thị xu hướng cải thiện và phân tích chi tiết
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressReportResponse {
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reportStartDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reportEndDate;
    
    private String reportPeriod; // "daily", "weekly", "monthly"
    
    // Tóm tắt báo cáo
    private ReportSummary summary;
    
    // Dữ liệu chi tiết theo ngày
    private List<DailyProgress> dailyProgress;
    
    // Phân tích và đề xuất
    private String analysisText; // phân tích chi tiết bằng văn bản
    private List<String> recommendations; // danh sách đề xuất cải thiện
    private List<String> achievements; // danh sách thành tích đã đạt được
    



}