package com.fit.progresstrackingservice.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressSummary {
    private String userId;
    private Integer totalReadingSessions;
    private Integer totalListeningSessions;
    private Integer totalPracticingSessions;
    private Double averageReadingAccuracy;
    private Double averageListeningAccuracy;
    private Double averagePracticingAccuracy;
    private Long totalTimeSpent; // in seconds
    private LocalDateTime lastActivity;
    
    // Computed fields
    public Integer getTotalSessions() {
        return (totalReadingSessions != null ? totalReadingSessions : 0) +
               (totalListeningSessions != null ? totalListeningSessions : 0) +
               (totalPracticingSessions != null ? totalPracticingSessions : 0);
    }
    
    public Double getOverallAccuracy() {
        double total = 0.0;
        int count = 0;
        
        if (averageReadingAccuracy != null) {
            total += averageReadingAccuracy;
            count++;
        }
        if (averageListeningAccuracy != null) {
            total += averageListeningAccuracy;
            count++;
        }
        if (averagePracticingAccuracy != null) {
            total += averagePracticingAccuracy;
            count++;
        }
        
        return count > 0 ? total / count : 0.0;
    }
    
    public String getFormattedTotalTime() {
        if (totalTimeSpent == null) return "0h 0m";
        
        long hours = totalTimeSpent / 3600L;
        long minutes = (totalTimeSpent % 3600L) / 60L;
        
        return String.format("%dh %dm", hours, minutes);
    }
}