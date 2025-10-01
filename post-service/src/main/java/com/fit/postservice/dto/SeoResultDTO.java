package com.fit.postservice.dto;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class SeoResultDTO {
    private String seoTitle;
    private List<String> keywords;
}
