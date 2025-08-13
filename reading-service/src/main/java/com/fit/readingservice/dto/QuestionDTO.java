package com.fit.readingservice.dto;

import com.fit.readingservice.constant.QuestionLevel;
import com.fit.readingservice.constant.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuestionDTO {
    private Long id;
    private String questionNumber;
    private String sectionTitle;
    private QuestionType questionType;
    private QuestionLevel questionLevel;
    private String questionText;
    private List<String> options;
    private String correctAnswer;
    private String explanation;
}
