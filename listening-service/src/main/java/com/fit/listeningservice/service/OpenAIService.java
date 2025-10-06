package com.fit.listeningservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class OpenAIService {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient;
    private final String apiKey;
    private final String model;
    private final int timeoutMs;

    public OpenAIService(WebClient.Builder webClientBuilder,
                         @Value("${openai.api-url}") String baseUrl,
                         @Value("${openai.api-key}") String apiKey,
                         @Value("${openai.model}") String model,
                         @Value("${openai.timeout-ms}") int timeoutMs) {
        this.apiKey = apiKey;
        this.model = model;
        this.timeoutMs = timeoutMs;
        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * Sinh gợi ý đáp án thông minh chỉ dựa trên transcript + image + audio
     */
    public String generateHint(String transcript, String imageUrl, String audioUrl) {
        try {
            String systemPrompt = """
                        You are an English learning assistant.\s
                                    Based on the transcript, image, and audio,\s
                                    generate a short helpful hint (<= 20 words)\s
                                    to help the learner answer the question correctly.
                    """;

            String userPrompt = String.format("""
                            Transcript: %s
                            Image URL: %s
                            Audio URL: %s
                            
                            Respond with one short sentence only as a hint.
                            """,
                    transcript == null ? "" : transcript,
                    imageUrl == null ? "" : imageUrl,
                    audioUrl == null ? "" : audioUrl
            );

            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    ),
                    "temperature", 0.7,
                    "max_tokens", 50
            );

            String resp = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(Duration.ofMillis(timeoutMs));

            log.info("=== OpenAI raw response === \n{}", resp);

            JsonNode root = objectMapper.readTree(resp);
            String content = root.path("choices").get(0).path("message").path("content").asText("").trim();

            if (content.length() > 100) {
                content = content.substring(0, 100) + "...";
            }

            return content;
        } catch (Exception e) {
            log.error("OpenAI hint generation failed", e);
            return "Unable to generate hint right now.";
        }
    }
}
