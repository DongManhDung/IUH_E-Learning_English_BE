package com.fit.readingservice.dto.quiz;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fit.readingservice.constant.SectionTitle;
import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuestionRandomDTO {
    private Long questionId;
    private SectionTitle sectionTitle;
    private String questionText;
    private List<String> options;
    private String passageText; // Cho part 7
}

