package com.fit.readingservice.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncorrectQuestionDTO {
    private Long questionId; // id câu sai
    private String selectedAnswer; // đáp án user đã chọn (sai)
}
