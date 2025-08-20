package com.fit.listeningservice.dto;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PartDTO {
    // FlattenDTO: Từ part -> Question luôn
    private String partName;
    private List<QuestionDTO> questions;
}
