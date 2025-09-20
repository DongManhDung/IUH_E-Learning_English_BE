package com.fit.enrollmentservice.service.exercises;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.enrollmentservice.dto.response.AiScoreResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class OpenAIClient {
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final WebClient webClient;
    private final String baseUrl;
    private final String apiKey;
    private final String model;

    public OpenAIClient(WebClient.Builder webClientBuilder,
                        @Value("${openai.api-url}") String baseUrl,
                        @Value("${openai.api-key}") String apiKey,
                        @Value("${openai.model}") String model,
                        @Value("${openai.timeout-ms}") int timeoutMs) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.webClient = webClientBuilder
                .baseUrl(this.baseUrl)
                .build();
    }

    // Gửi essay tới OpenAI, yêu cầu model trả về DTO AiScoreResult
    public AiScoreResult scoreEssay(String essay, String question, String imageUrl, double maxScore) {
        try {
            // Prompt mẫu: hướng dẫn model trả về JSON
            String systemPrompt = """
            You are a professional English teacher. Evaluate the student's short essay and return a JSON object only.
            Output MUST be valid JSON and nothing else. JSON format:
            {
              "score": number between 0 and 100,
              "feedback": "short feedback text (1-2 sentences)",
              "detail": { optional structured breakdown e.g. { "grammar": 30, "vocab": 30, "coherence": 40 } }
            }
            Score must reflect grammar, vocabulary, coherence and relevance.
            """;

            // Prompt cho user
            StringBuilder userPrompt = new StringBuilder();
            if (question != null && !question.isBlank()) {
                userPrompt.append("Question: ").append(question).append("\n\n");
            }
            if (imageUrl != null && !imageUrl.isBlank()) {
                userPrompt.append("Here is an image related to the question: ").append(imageUrl).append("\n\n");
            }
            userPrompt.append("Essay for evaluation:\n\n").append(essay)
                    .append("\n\nRespond with the JSON described.");

            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt.toString())
                    ),
                    "temperature", 0.0,
                    "max_tokens", 500
            );

            String resp = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(Duration.ofMillis(30000));

            // === Debug logging ===
            System.out.println("=== RAW OpenAI RESPONSE ===");
            System.out.println(resp);

            // Parse
            JsonNode root = objectMapper.readTree(resp);
            JsonNode contentNode = root.path("choices").get(0).path("message").path("content");
            String contentText = contentNode.isMissingNode() ? "" : contentNode.asText();

            System.out.println("=== Extracted contentText ===");
            System.out.println(contentText);

            // Extract JSON
            String jsonText = extractJson(contentText);
            if (jsonText == null) {
                jsonText = contentText;
            }
            System.out.println("=== Extracted jsonText ===");
            System.out.println(jsonText);

            JsonNode json;
            try {
                json = objectMapper.readTree(jsonText);
            } catch (Exception parseEx) {
                // Nếu không parse được thì trả về feedback là raw content luôn
                return new AiScoreResult(0.0, "Parse failed, raw: " + contentText, null);
            }

            // Score
            double score = json.has("score") ? json.get("score").asDouble(Double.NaN) : Double.NaN;
            if (Double.isNaN(score)) {
                String digits = extractFirstNumber(contentText);
                score = digits == null ? 0.0 : Double.parseDouble(digits);
            }

            // Feedback
            String feedback = "";
            if (json.has("feedback")) {
                feedback = json.get("feedback").asText();
            }

            JsonNode detail = json.has("detail") ? json.get("detail") : null;

            // Chuẩn hóa điểm
            if (score < 0) score = 0;
            if (score > maxScore) score = maxScore;

            return new AiScoreResult(score, feedback, detail);

        } catch (Exception ex) {
            throw new RuntimeException("OpenAI score request failed", ex);
        }
    }


    // Phương thức trích xuất khối JSON từ text
    private String extractJson(String text) {
        Pattern p = Pattern.compile("\\{.*}", Pattern.DOTALL);
        Matcher m = p.matcher(text);
        if (m.find()) return m.group();
        return null;
    }
    // Phương thức trích xuất số thực đầu tiên từ text
    private String extractFirstNumber(String text) {
        Pattern p = Pattern.compile("([0-9]{1,3}(?:\\.[0-9]+)?)");
        Matcher m = p.matcher(text);
        if (m.find()) return m.group(1);
        return null;
    }
}
