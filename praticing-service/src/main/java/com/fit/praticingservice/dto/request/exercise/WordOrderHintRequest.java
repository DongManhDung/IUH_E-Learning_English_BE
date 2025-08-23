package com.fit.praticingservice.dto.request.exercise;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class WordOrderHintRequest {
    private Long sentenceId;
}
