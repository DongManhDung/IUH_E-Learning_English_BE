package com.fit.postservice.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fit.postservice.dto.SeoResultDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class OpenAIClient {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient;
    private final String apiKey;
    private final String model;

    public OpenAIClient(WebClient.Builder webClientBuilder,
                        @Value("${openai.api-url}") String baseUrl,
                        @Value("${openai.api-key}") String apiKey,
                        @Value("${openai.model}") String model,
                        @Value("${openai.timeout-ms}") int timeoutMs) {
        this.apiKey = apiKey;
        this.model = model;
        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    // Sinh SEO Title và Keywords cho một bài viết
    public SeoResultDTO generateSeo(String title, String description) {
        try {
            // Prompt cho GPT
            String systemPrompt = """
            You are an SEO assistant for English learning content.
            Generate SEO metadata. Output JSON only with fields:
            {
              "seoTitle": "short title, max 60 characters",
              "keywords": ["kw1", "kw2", "kw3"]
            }
            """;

            String userPrompt = String.format("""
                Blog Post:
                Title: %s
                Description: %s

                Respond with JSON only.
                """, title, description);

            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    ),
                    "temperature", 0.5,
                    "max_tokens", 150
            );

            String resp = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(Duration.ofMillis(30000));

            log.info("=== RAW OpenAI RESPONSE === \n{}", resp);

            // Parse JSON
            JsonNode root = objectMapper.readTree(resp);
            String contentText = root.path("choices").get(0).path("message").path("content").asText("");

            log.info("=== Extracted contentText === \n{}", contentText);

            String jsonText = extractJson(contentText);
            if (jsonText == null) {
                jsonText = contentText;
            }

            log.info("=== Extracted jsonText === \n{}", jsonText);

            return objectMapper.readValue(jsonText, SeoResultDTO.class);

        } catch (Exception ex) {
            throw new RuntimeException("OpenAI SEO generation failed", ex);
        }
    }

    private String extractJson(String text) {
        Pattern p = Pattern.compile("\\{.*}", Pattern.DOTALL);
        Matcher m = p.matcher(text);
        if (m.find()) return m.group();
        return null;
    }
}
