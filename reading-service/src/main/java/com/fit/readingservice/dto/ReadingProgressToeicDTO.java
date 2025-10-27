package com.fit.readingservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fit.readingservice.constant.SectionTitle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadingProgressToeicDTO {
    private String userId;
    private Long itemId;
    private Long sectionId;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private SectionTitle part;
    private Integer completionPercentage;
    private Long timeSpentSeconds;
    private String status; // STARTED, IN_PROGRESS, COMPLETED
    private List<IncorrectQuestionDTO> incorrectQuestions = new ArrayList<>();
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    private LocalDateTime endTime;
    private Integer wrongCount = 0; // số câu sai
    public void recomputeStats() {
        this.wrongCount = (incorrectQuestions == null) ? 0 : incorrectQuestions.size();
        if (totalQuestions != null && totalQuestions > 0) {
            int answered = Math.max(0, (correctAnswers == null ? 0 : correctAnswers));
            this.completionPercentage = (int) Math.round((answered * 100.0) / totalQuestions);
        }
    }
    public void addIncorrect(Long questionId,  String selectedAnswer) {
        if (questionId == null) return;
        if (incorrectQuestions == null) incorrectQuestions = new ArrayList<>();
        incorrectQuestions.add(new IncorrectQuestionDTO(questionId, selectedAnswer));
        this.wrongCount = incorrectQuestions.size();
    }
    public void setIncorrectQuestions(List<IncorrectQuestionDTO> incorrectQuestions) {
        this.incorrectQuestions = incorrectQuestions;
        this.wrongCount = (incorrectQuestions == null) ? 0 : incorrectQuestions.size();
    }
}
