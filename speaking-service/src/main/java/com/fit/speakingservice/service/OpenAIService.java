package com.fit.speakingservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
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

    private final String transcribeModel;

    public OpenAIService(WebClient.Builder webClientBuilder,
                         @Value("${openai.api-url}") String baseUrl,
                         @Value("${openai.api-key}") String apiKey,
                         @Value("${openai.model}") String model,
                         @Value("${openai.transcribe-model}") String transcribeModel,
                         @Value("${openai.timeout-ms}") int timeoutMs) {
        this.apiKey = apiKey;
        this.model = model;
        this.transcribeModel = transcribeModel;
        this.timeoutMs = timeoutMs;
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    /**
     * Gửi file audio sang OpenAI để lấy transcript
     */
    public String transcribeAudio(MultipartFile audioFile) {
        try {
            String resp = webClient.post()
                    .uri("/audio/transcriptions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData("model", transcribeModel)
                            .with("file", audioFile.getResource()))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(Duration.ofMillis(timeoutMs));

            log.info("=== OpenAI transcription raw response === \n{}", resp);

            JsonNode root = objectMapper.readTree(resp);
            return root.path("text").asText("");
        } catch (IOException e) {
            log.error("Failed to read audio file", e);
            return "";
        } catch (Exception e) {
            log.error("OpenAI transcription failed", e);
            return "";
        }
    }

    /**
     * Gửi transcript + thông tin câu hỏi sang OpenAI để chấm điểm Speaking
     */
    public String evaluateSpeakingAnswer(String questionType,
                                         String questionContent,
                                         String imageUrl,
                                         String questionLevel,
                                         String transcript) {
        try {
            String systemPrompt = """
                    You are an expert TOEIC Speaking examiner.
                    Evaluate the learner’s spoken response based on:
                    - The question type (e.g., Read a text aloud, Describe a picture, Respond to questions)
                    - The question content (prompt)
                    - The image (if any)
                    - The user's transcript (text from their audio)

                    Respond ONLY in valid JSON:
                    {
                      "fluency_score": 0-10,
                      "pronunciation_score": 0-10,
                      "grammar_score": 0-10,
                      "vocabulary_score": 0-10,
                      "content_relevance_score": 0-10,
                      "overall_score": 0-10,
                      "feedback": "short and specific feedback"
                    }
                    """;

            String userPrompt = String.format("""
                    Question Type: %s
                    Question Content: %s
                    Image URL: %s
                    Question Level: %s
                    Learner Transcript: %s
                    """,
                    questionType,
                    questionContent,
                    imageUrl == null ? "N/A" : imageUrl,
                    questionLevel,
                    transcript
            );

            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    ),
                    "temperature", 0.3,
                    "max_tokens", 400
            );

            String resp = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(Duration.ofMillis(timeoutMs));

            log.info("=== OpenAI evaluation raw response === \n{}", resp);

            JsonNode root = objectMapper.readTree(resp);
            String content = root.path("choices").get(0).path("message").path("content").asText("").trim();

            if (!content.startsWith("{")) {
                content = content.substring(content.indexOf("{"));
            }

            return content;
        } catch (Exception e) {
            log.error("OpenAI speaking evaluation failed", e);
            return """
                    {
                      "fluency_score": 0,
                      "pronunciation_score": 0,
                      "grammar_score": 0,
                      "vocabulary_score": 0,
                      "content_relevance_score": 0,
                      "overall_score": 0,
                      "feedback": "Unable to evaluate right now. Please try again."
                    }
                    """;
        }
    }
}
