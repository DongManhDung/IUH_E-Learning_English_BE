package com.fit.enrollmentservice.service.exercises;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.Map;

@Component
public class AssemblyAIClient {
    private final WebClient webClient;
    private final String apiKey;

    public AssemblyAIClient(@Value("${assemblyai.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl("https://api.assemblyai.com/v2")
                .build();
    }

    // Upload audio file và trả về upload_url
    private String uploadAudio(MultipartFile audioFile) throws IOException {
        byte[] fileBytes = audioFile.getBytes();

        JsonNode response = webClient.post()
                .uri("/upload")
                .header("Authorization", apiKey)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .bodyValue(fileBytes)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        return response.get("upload_url").asText();
    }

    // Transcribe audio từ upload_url và trả về text
    public String transcribe(MultipartFile audioFile) {
        try {
            String uploadUrl = uploadAudio(audioFile);

            JsonNode transcriptResponse = webClient.post()
                    .uri("/transcript")
                    .header("Authorization", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue("{\"audio_url\":\"" + uploadUrl + "\"}")
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (transcriptResponse.has("error")) {
                throw new RuntimeException("AssemblyAI returned error: " + transcriptResponse.get("error").asText());
            }

            String transcriptId = transcriptResponse.get("id").asText();

            // Poll kết quả
            while (true) {
                JsonNode statusResponse = webClient.get()
                        .uri("/transcript/" + transcriptId)
                        .header("Authorization", apiKey)
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block();

                String status = statusResponse.get("status").asText();
                if ("completed".equals(status)) {
                    return statusResponse.get("text").asText();
                } else if ("error".equals(status)) {
                    throw new RuntimeException("Transcription failed: " + statusResponse.toPrettyString());
                }

                Thread.sleep(2000); // Poll mỗi 2s
            }
        } catch (Exception e) {
            throw new RuntimeException("AssemblyAI transcription error", e);
        }
    }

}
