package com.fit.praticingservice.dto;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MultipleChoiceDTO {
    private String questionText;
    private List<String> options;
}
