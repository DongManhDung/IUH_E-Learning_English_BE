package com.fit.readingservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemDTO {
    private Long id;
    private String passageNumber;
    private String passageTitle;
    private String passageText;
    private SectionDTO section;
    private List<QuestionDTO> questions;

}
