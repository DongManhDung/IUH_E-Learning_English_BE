package com.fit.readingservice.dto;

import com.fit.readingservice.constant.SectionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SectionDTO {
    private Long id;
    private String sectionTitle;
    private SectionType type;

}
