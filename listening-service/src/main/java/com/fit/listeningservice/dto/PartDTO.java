package com.fit.listeningservice.dto;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PartDTO {
    private String partName;
    private List<QuestionDTO> questions;
}
