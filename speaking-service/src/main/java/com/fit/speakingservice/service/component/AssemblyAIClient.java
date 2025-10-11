package com.fit.speakingservice.service.component;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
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
    private String uploadAudio(MultipartFile audioFile) {
        try {
            byte[] fileBytes = audioFile.getBytes();

            JsonNode response = webClient.post()
                    .uri("/upload")
                    .header("Authorization", apiKey)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .bodyValue(fileBytes)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            String uploadUrl = response.get("upload_url").asText();
            log.info("✅ Uploaded to AssemblyAI: {}", uploadUrl);
            return uploadUrl;
        } catch (Exception e) {
            log.error("❌ Failed to upload to AssemblyAI", e);
            throw new RuntimeException("Upload to AssemblyAI failed", e);
        }
    }

    // Transcribe audio từ upload_url và trả về bản transcript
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
            log.info("🕒 AssemblyAI processing ID: {}", transcriptId);

            // Poll kết quả đến khi hoàn tất
            while (true) {
                JsonNode statusResponse = webClient.get()
                        .uri("/transcript/" + transcriptId)
                        .header("Authorization", apiKey)
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block();

                String status = statusResponse.get("status").asText();
                if ("completed".equals(status)) {
                    String text = statusResponse.get("text").asText();
                    log.info("✅ AssemblyAI transcript completed: {}", text);
                    return text;
                } else if ("error".equals(status)) {
                    log.error("❌ AssemblyAI transcription failed: {}", statusResponse);
                    throw new RuntimeException("Transcription failed");
                }

                Thread.sleep(2000); // Poll every 2s
            }
        } catch (Exception e) {
            log.error("❌ AssemblyAI transcription error", e);
            throw new RuntimeException("AssemblyAI transcription error", e);
        }
    }
}
