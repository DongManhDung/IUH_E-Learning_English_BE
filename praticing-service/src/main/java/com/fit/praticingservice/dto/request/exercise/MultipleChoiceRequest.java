package com.fit.praticingservice.dto.request.exercise;

import com.fit.praticingservice.dto.MultipleChoiceDTO;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MultipleChoiceRequest {
    private MultipleChoiceDTO multipleChoiceDTO;
    private String selectedAnswer;
}
