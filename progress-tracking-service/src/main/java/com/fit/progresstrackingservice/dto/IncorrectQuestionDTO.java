package com.fit.progresstrackingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncorrectQuestionDTO {
    private Long questionId; // id câu sai
    private String selectedAnswer; // đáp án user đã chọn (sai)
}