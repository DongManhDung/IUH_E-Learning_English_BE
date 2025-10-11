package com.fit.speakingservice.controller;

import com.fit.speakingservice.constant.QuestionType;
import com.fit.speakingservice.entity.ToeicSpeaking;
import com.fit.speakingservice.service.ToeicSpeakingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/speaking-serivce/api/toeic-speaking")
@RequiredArgsConstructor
public class ToeicSpeakingController {
    private final ToeicSpeakingService toeicSpeakingService;

    @GetMapping("/all")
    public ResponseEntity<List<ToeicSpeaking>> getAll() {
        return ResponseEntity.ok(toeicSpeakingService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ToeicSpeaking> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(toeicSpeakingService.getById(id));
    }

    @PostMapping("/create")
    public ResponseEntity<ToeicSpeaking> create(@RequestBody ToeicSpeaking speaking) {
        return ResponseEntity.ok(toeicSpeakingService.create(speaking));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ToeicSpeaking> update(@PathVariable("id") Long id, @RequestBody ToeicSpeaking speaking) {
        return ResponseEntity.ok(toeicSpeakingService.update(id, speaking));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        toeicSpeakingService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/question-types")
    public ResponseEntity<List<Map<String, String>>> getQuestionContents() {
        List<Map<String, String>> list = Arrays.stream(QuestionType.values())
                .map(q -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("name", q.name());
                    map.put("label", q.getContent());
                    return map;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    // Phương thức lấy ngẫu nhiên một câu hỏi theo QuestionType
    @GetMapping("/random-by-question-type")
    public ResponseEntity<ToeicSpeaking> getRandomByType(@RequestParam("type") QuestionType type) {
        return ResponseEntity.ok(toeicSpeakingService.getRandomByType(type));
    }

    // Phương thức chấm điểm phần thi nói của thí sinh gọi sang OpenAIService
    @PostMapping(value = "/evaluate-speaking", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> evaluateSpeaking(
            @RequestParam Long questionId,
            @RequestPart("audioFile") MultipartFile audioFile) {

        if (audioFile.isEmpty()) {
            throw new RuntimeException("File audio không được trống");
        }

        // Log file để debug
        String contentType = audioFile.getContentType();
        String filename = audioFile.getOriginalFilename();
        System.out.println("Upload from client => contentType: " + contentType + ", filename: " + filename);

        // Validate MIME type
        if (contentType != null && !(contentType.startsWith("audio/") || contentType.startsWith("video/"))) {
            throw new RuntimeException("Chỉ hỗ trợ file âm thanh/video có audio track");
        }

        // Validate phần mở rộng
        if (filename != null && !(filename.endsWith(".mp3") || filename.endsWith(".wav")
                || filename.endsWith(".m4a") || filename.endsWith(".aac")
                || filename.endsWith(".ogg") || filename.endsWith(".webm")
                || filename.endsWith(".mp4") || filename.endsWith(".3gp")
                || filename.endsWith(".caf"))) {
            throw new RuntimeException("Định dạng file không hợp lệ. Hỗ trợ: mp3, wav, m4a, aac, ogg, webm, mp4, 3gp, caf");
        }

        String result = toeicSpeakingService.evaluateSpeaking(questionId, audioFile);
        return ResponseEntity.ok(result);
    }
}
