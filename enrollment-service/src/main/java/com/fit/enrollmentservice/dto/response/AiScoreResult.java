package com.fit.enrollmentservice.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiScoreResult {
    private double score;
    private String feedback;
    private JsonNode detail;
}
